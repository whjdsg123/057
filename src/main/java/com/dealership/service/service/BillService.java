package com.dealership.service.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dealership.service.common.BusinessException;
import com.dealership.service.entity.*;
import com.dealership.service.enums.BillStatusEnum;
import com.dealership.service.enums.PaymentMethodEnum;
import com.dealership.service.mapper.*;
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

        PaymentRecord paymentRecord = new PaymentRecord();
        paymentRecord.setPaymentNo(generatePaymentNo());
        paymentRecord.setBillId(billId);
        paymentRecord.setOrderId(bill.getOrderId());
        paymentRecord.setCustomerId(customerId);
        paymentRecord.setPaymentMethod(paymentMethod);
        paymentRecord.setAmount(unpaidAmount);
        paymentRecord.setTransactionId(generateTransactionId());
        paymentRecord.setStatus("SUCCESS");
        paymentRecord.setRemark("模拟支付成功");
        paymentRecordMapper.insert(paymentRecord);

        bill.setPaidAmount(bill.getTotalAmount());
        bill.setStatus(BillStatusEnum.PAID.getCode());
        bill.setPaymentMethod(paymentMethod);
        bill.setPaidTime(LocalDateTime.now());
        billMapper.updateById(bill);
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

    private String generateTransactionId() {
        return "TXN" + System.currentTimeMillis() + String.format("%06d", (int) (Math.random() * 1000000));
    }
}
