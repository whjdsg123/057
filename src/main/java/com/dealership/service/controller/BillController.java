package com.dealership.service.controller;

import com.dealership.service.common.Result;
import com.dealership.service.entity.Bill;
import com.dealership.service.entity.Review;
import com.dealership.service.payment.PaymentResult;
import com.dealership.service.security.UserPrincipal;
import com.dealership.service.service.BillService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Api(tags = "账单与支付接口")
@RestController
@RequestMapping("/api/bills")
@RequiredArgsConstructor
public class BillController {

    private final BillService billService;

    @ApiOperation("获取账单详情")
    @GetMapping("/{id}")
    public Result<Bill> getBillById(@PathVariable Long id) {
        Bill bill = billService.getBillById(id);
        return Result.success(bill);
    }

    @ApiOperation("根据工单ID获取账单")
    @GetMapping("/order/{orderId}")
    public Result<Bill> getBillByOrderId(@PathVariable Long orderId) {
        Bill bill = billService.getBillByOrderId(orderId);
        return Result.success(bill);
    }

    @ApiOperation("创建支付订单")
    @PostMapping("/{id}/payment/create")
    public Result<PaymentResult> createPayment(
            @PathVariable Long id,
            @RequestParam String paymentType,
            @RequestParam(required = false) String openId,
            HttpServletRequest request) {
        String clientIp = getClientIp(request);
        PaymentResult result = billService.createPayment(id, paymentType, clientIp, openId);
        return Result.success(result);
    }

    @ApiOperation("查询支付状态")
    @GetMapping("/{id}/payment/query")
    public Result<PaymentResult> queryPayment(
            @PathVariable Long id,
            @RequestParam String paymentType) {
        PaymentResult result = billService.queryPayment(id, paymentType);
        return Result.success(result);
    }

    @ApiOperation("支付账单（模拟/确认支付）")
    @PostMapping("/{id}/pay")
    public Result<Void> payBill(
            @PathVariable Long id,
            @RequestParam String paymentMethod,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        Long customerId = userPrincipal != null ? userPrincipal.getUserId() : null;
        billService.payBill(id, paymentMethod, customerId);
        return Result.success();
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}

@Api(tags = "客户评价接口")
@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
class ReviewController {

    private final BillService billService;

    @ApiOperation("创建评价")
    @PostMapping
    public Result<Review> createReview(@RequestBody Review review) {
        Review saved = billService.createReview(review);
        return Result.success(saved);
    }

    @ApiOperation("根据工单ID获取评价")
    @GetMapping("/order/{orderId}")
    public Result<Review> getReviewByOrderId(@PathVariable Long orderId) {
        Review review = billService.getReviewByOrderId(orderId);
        return Result.success(review);
    }

    @ApiOperation("获取技师评价列表")
    @GetMapping("/technician/{technicianId}")
    public Result<List<Review>> getReviewsByTechnicianId(@PathVariable Long technicianId) {
        List<Review> reviews = billService.getReviewsByTechnicianId(technicianId);
        return Result.success(reviews);
    }
}
