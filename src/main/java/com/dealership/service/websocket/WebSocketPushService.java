package com.dealership.service.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class WebSocketPushService {

    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketPushService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void pushToUser(Long userId, String destination, Object payload) {
        String userDestination = "/user/" + userId + destination;
        log.info("向用户 {} 推送消息到 {}: {}", userId, userDestination, payload);
        messagingTemplate.convertAndSendToUser(String.valueOf(userId), destination, payload);
    }

    public void pushToAll(String destination, Object payload) {
        log.info("向所有用户推送消息到 {}: {}", destination, payload);
        messagingTemplate.convertAndSend(destination, payload);
    }

    public void pushWorkOrderStatusChange(Long orderId, String oldStatus, String newStatus, String message) {
        Map<String, Object> data = new HashMap<>();
        data.put("type", "WORK_ORDER_STATUS");
        data.put("orderId", orderId);
        data.put("oldStatus", oldStatus);
        data.put("newStatus", newStatus);
        data.put("message", message);
        data.put("timestamp", System.currentTimeMillis());

        pushToAll("/topic/work-order/status", data);
        log.info("推送工单状态变化: orderId={}, {} -> {}", orderId, oldStatus, newStatus);
    }

    public void pushWorkOrderToCustomer(Long customerId, Long orderId, String status, String message) {
        Map<String, Object> data = new HashMap<>();
        data.put("type", "CUSTOMER_ORDER_UPDATE");
        data.put("orderId", orderId);
        data.put("status", status);
        data.put("message", message);
        data.put("timestamp", System.currentTimeMillis());

        if (customerId != null) {
            pushToUser(customerId, "/queue/order-updates", data);
        }
        log.info("向客户 {} 推送工单更新: orderId={}, status={}", customerId, orderId, status);
    }

    public void pushInventoryAlert(Long partId, String partName, Integer currentStock, Integer minStock) {
        Map<String, Object> data = new HashMap<>();
        data.put("type", "INVENTORY_ALERT");
        data.put("partId", partId);
        data.put("partName", partName);
        data.put("currentStock", currentStock);
        data.put("minStock", minStock);
        data.put("message", "配件【" + partName + "】库存不足，当前库存: " + currentStock + "，最低库存: " + minStock);
        data.put("timestamp", System.currentTimeMillis());

        pushToAll("/topic/inventory/alerts", data);
        log.warn("推送库存预警: partId={}, partName={}, current={}, min={}", partId, partName, currentStock, minStock);
    }

    public void pushPurchaseRequest(Long requestId, String requestNo, String partName, Integer requestQuantity) {
        Map<String, Object> data = new HashMap<>();
        data.put("type", "PURCHASE_REQUEST");
        data.put("requestId", requestId);
        data.put("requestNo", requestNo);
        data.put("partName", partName);
        data.put("requestQuantity", requestQuantity);
        data.put("message", "新采购申请: " + partName + " x " + requestQuantity);
        data.put("timestamp", System.currentTimeMillis());

        pushToAll("/topic/purchase/requests", data);
        log.info("推送采购申请通知: requestId={}, requestNo={}", requestId, requestNo);
    }

    public void pushPaymentSuccess(Long orderId, Long billId, java.math.BigDecimal amount) {
        Map<String, Object> data = new HashMap<>();
        data.put("type", "PAYMENT_SUCCESS");
        data.put("orderId", orderId);
        data.put("billId", billId);
        data.put("amount", amount);
        data.put("message", "支付成功，金额: " + amount + "元");
        data.put("timestamp", System.currentTimeMillis());

        pushToAll("/topic/payment/success", data);
        log.info("推送支付成功通知: orderId={}, amount={}", orderId, amount);
    }
}
