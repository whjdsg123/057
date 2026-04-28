package com.dealership.service.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dealership.service.common.BusinessException;
import com.dealership.service.entity.*;
import com.dealership.service.enums.BillStatusEnum;
import com.dealership.service.enums.PaymentMethodEnum;
import com.dealership.service.mapper.*;
import com.dealership.service.notification.NotificationService;
import com.dealership.service.payment.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BillService {

    private final BillMapper billMapper;
    private final PaymentRecordMapper paymentRecordMapper;
    private final WorkOrderMapper workOrderMapper;
    private final ReviewMapper reviewMapper;
    private final PaymentServiceFactory paymentServiceFactory;
    private final NotificationService notificationService;

    @Transactional(rollbackFor = Exception.class)
    public PaymentResult createPayment(Long billId, String paymentType, String clientIp, String openId) {
        Bill bill = billMapper.selectById(billId);
        if (bill == null || bill.getDeleted() == 1) {
            throw new BusinessException("账单不存在");
        }

        if (!BillStatusEnum.PENDING.getCode().equals(bill.getStatus()) 
                && !BillStatusEnum.PARTIAL.getCode().equals(bill.getStatus())) {
            throw new BusinessException("当前账单状态不可支付");
        }

        BigDecimal unpaidAmount = bill.getTotalAmount().subtract(bill.getPaidAmount());
        if (unpaidAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("账单已全额支付");
        }

        PaymentService paymentService = paymentServiceFactory.getPaymentService(paymentType);
        if (paymentService == null) {
            throw new BusinessException("不支持的支付方式: " + paymentType);
        }

        PaymentRequest request = PaymentRequest.builder()
                .orderNo(bill.getBillNo())
                .billId(billId)
                .customerId(bill.getCustomerId())
                .amount(unpaidAmount)
                .subject("4S店维修服务费用")
                .body("工单号: " + bill.getOrderId() + " 的维修费用")
                .clientIp(clientIp)
                .openId(openId)
                .build();

        PaymentResult result = paymentService.createPayment(request);
        
        if (!result.isSuccess()) {
            throw new BusinessException("创建支付订单失败: " + result.getMessage());
        }

        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public void payBill(Long billId, String paymentMethod, Long customerId) {
        Bill bill = billMapper.selectById(billId);
        if (bill == null || bill.getDeleted() == 1) {
            throw new BusinessException("账单不存在");
        }

        if (!BillStatusEnum.PENDING.getCode().equals(bill.getStatus()) 
                && !BillStatusEnum.PARTIAL.getCode().equals(bill.getStatus())) {
            throw new BusinessException("当前账单状态不可支付");
        }

        BigDecimal unpaidAmount = bill.getTotalAmount().subtract(bill.getPaidAmount());
        if (unpaidAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("账单已全额支付");
        }

        PaymentService paymentService = paymentServiceFactory.getPaymentService(paymentMethod);
        PaymentRequest paymentRequest = PaymentRequest.builder()
                .orderNo(bill.getBillNo())
                .billId(billId)
                .customerId(customerId)
                .amount(unpaidAmount)
                .build();

        PaymentResult paymentResult = null;
        if (paymentService instanceof MockPaymentServiceImpl) {
            paymentResult = ((MockPaymentServiceImpl) paymentService).simulatePaySuccess(paymentRequest);
        } else {
            paymentResult = paymentService.queryPayment(bill.getBillNo());
        }

        if (paymentResult == null || !paymentResult.isSuccess()) {
            throw new BusinessException("支付未成功，无法确认");
        }

        PaymentRecord paymentRecord = new PaymentRecord();
        paymentRecord.setPaymentNo(generatePaymentNo());
        paymentRecord.setBillId(billId);
        paymentRecord.setOrderId(bill.getOrderId());
        paymentRecord.setCustomerId(customerId);
        paymentRecord.setPaymentMethod(paymentMethod);
        paymentRecord.setAmount(unpaidAmount);
        paymentRecord.setTransactionId(paymentResult.getTransactionId());
        paymentRecord.setStatus("SUCCESS");
        paymentRecord.setRemark("支付成功");
        paymentRecordMapper.insert(paymentRecord);

        bill.setPaidAmount(bill.getTotalAmount());
        bill.setStatus(BillStatusEnum.PAID.getCode());
        bill.setPaymentMethod(paymentMethod);
        bill.setPaidTime(LocalDateTime.now());
        billMapper.updateById(bill);

        notificationService.sendPaymentSuccessNotification(bill.getOrderId(), billId, unpaidAmount);
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentResult queryPayment(Long billId, String paymentType) {
        Bill bill = billMapper.selectById(billId);
        if (bill == null || bill.getDeleted() == 1) {
            throw new BusinessException("账单不存在");
        }

        PaymentService paymentService = paymentServiceFactory.getPaymentService(paymentType);
        return paymentService.queryPayment(bill.getBillNo());
    }

    public Bill getBillById(Long id) {
        Bill bill = billMapper.selectById(id);
        if (bill == null || bill.getDeleted() == 1) {
            throw new BusinessException("账单不存在");
        }
        return bill;
    }

    public Bill getBillByOrderId(Long orderId) {
        return billMapper.selectOne(
                new LambdaQueryWrapper<Bill>()
                        .eq(Bill::getOrderId, orderId)
                        .eq(Bill::getDeleted, 0)
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public Review createReview(Review review) {
        WorkOrder workOrder = workOrderMapper.selectById(review.getOrderId());
        if (workOrder == null || workOrder.getDeleted() == 1) {
            throw new BusinessException("工单不存在");
        }

        Bill bill = billMapper.selectOne(
                new LambdaQueryWrapper<Bill>()
                        .eq(Bill::getOrderId, review.getOrderId())
                        .eq(Bill::getStatus, BillStatusEnum.PAID.getCode())
                        .eq(Bill::getDeleted, 0)
        );
        if (bill == null) {
            throw new BusinessException("请先完成支付后再评价");
        }

        Review existReview = reviewMapper.selectOne(
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getOrderId, review.getOrderId())
                        .eq(Review::getDeleted, 0)
        );
        if (existReview != null) {
            throw new BusinessException("该工单已评价");
        }

        review.setTechnicianId(workOrder.getTechnicianId());
        review.setStatus(1);
        review.setDeleted(0);
        review.setCreatedTime(LocalDateTime.now());
        review.setUpdatedTime(LocalDateTime.now());
        reviewMapper.insert(review);
        return review;
    }

    public Review getReviewByOrderId(Long orderId) {
        return reviewMapper.selectOne(
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getOrderId, orderId)
                        .eq(Review::getDeleted, 0)
        );
    }

    public List<Review> getReviewsByTechnicianId(Long technicianId) {
        return reviewMapper.selectList(
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getTechnicianId, technicianId)
                        .eq(Review::getStatus, 1)
                        .eq(Review::getDeleted, 0)
                        .orderByDesc(Review::getCreatedTime)
        );
    }

    private String generatePaymentNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%04d", (int) (Math.random() * 10000));
        return "PY" + dateStr + random;
    }
}
