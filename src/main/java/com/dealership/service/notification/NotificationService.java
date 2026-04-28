package com.dealership.service.notification;

import com.dealership.service.entity.*;
import com.dealership.service.enums.WorkOrderStatusEnum;
import com.dealership.service.mapper.*;
import com.dealership.service.websocket.WebSocketPushService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final SmsService smsService;
    private final EmailService emailService;
    private final WebSocketPushService webSocketPushService;
    
    private final WorkOrderMapper workOrderMapper;
    private final CustomerMapper customerMapper;
    private final VehicleMapper vehicleMapper;
    private final SysUserMapper sysUserMapper;
    private final PartMapper partMapper;
    private final InventoryMapper inventoryMapper;
    
    @Value("${notification.sms.enabled:true}")
    private boolean smsEnabled;
    
    @Value("${notification.email.enabled:true}")
    private boolean emailEnabled;
    
    @Value("${notification.websocket.enabled:true}")
    private boolean websocketEnabled;

    @Async
    public void sendWorkOrderStatusNotification(Long orderId, String oldStatus, String newStatus) {
        WorkOrder workOrder = workOrderMapper.selectById(orderId);
        if (workOrder == null) {
            log.error("工单不存在，无法发送通知: orderId={}", orderId);
            return;
        }
        
        Customer customer = customerMapper.selectById(workOrder.getCustomerId());
        if (customer == null) {
            log.error("客户不存在，无法发送通知: customerId={}", workOrder.getCustomerId());
            return;
        }
        
        Vehicle vehicle = vehicleMapper.selectById(workOrder.getVehicleId());
        String oldStatusDesc = WorkOrderStatusEnum.getByCode(oldStatus) != null 
                ? WorkOrderStatusEnum.getByCode(oldStatus).getDesc() : oldStatus;
        String newStatusDesc = WorkOrderStatusEnum.getByCode(newStatus) != null 
                ? WorkOrderStatusEnum.getByCode(newStatus).getDesc() : newStatus;
        
        if (websocketEnabled) {
            webSocketPushService.pushWorkOrderStatusChange(orderId, oldStatus, newStatus, 
                    "工单状态已变更: " + oldStatusDesc + " → " + newStatusDesc);
            
            if (customer.getId() != null) {
                webSocketPushService.pushWorkOrderToCustomer(customer.getId(), orderId, newStatus, 
                        "您的工单【" + workOrder.getOrderNo() + "】状态已变更为: " + newStatusDesc);
            }
        }
        
        if (smsEnabled && customer.getPhone() != null && !customer.getPhone().isEmpty()) {
            Map<String, String> smsParams = new HashMap<>();
            smsParams.put("orderNo", workOrder.getOrderNo());
            smsParams.put("plateNumber", vehicle != null ? vehicle.getPlateNumber() : "");
            smsParams.put("oldStatus", oldStatusDesc);
            smsParams.put("newStatus", newStatusDesc);
            
            smsService.sendSms(customer.getPhone(), SmsTemplateEnum.WORK_ORDER_STATUS_CHANGE.getCode(), smsParams);
            log.info("发送工单状态短信: phone={}, orderNo={}, status={}", customer.getPhone(), workOrder.getOrderNo(), newStatusDesc);
        }
        
        if (emailEnabled && customer.getEmail() != null && !customer.getEmail().isEmpty()) {
            try {
                Map<String, Object> emailVariables = new HashMap<>();
                emailVariables.put("customerName", customer.getRealName());
                emailVariables.put("orderNo", workOrder.getOrderNo());
                emailVariables.put("plateNumber", vehicle != null ? vehicle.getPlateNumber() : "");
                emailVariables.put("oldStatus", oldStatusDesc);
                emailVariables.put("newStatus", newStatusDesc);
                emailVariables.put("oldStatusClass", getStatusClass(oldStatus));
                emailVariables.put("newStatusClass", getStatusClass(newStatus));
                emailVariables.put("updateTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                emailVariables.put("message", "您的车辆维修工单状态已更新，请知悉。");
                
                emailService.sendHtmlEmailWithTemplate(
                        customer.getEmail(),
                        "【4S店售后】工单状态变更通知",
                        "email/work-order-status",
                        emailVariables
                );
                log.info("发送工单状态邮件: email={}, orderNo={}", customer.getEmail(), workOrder.getOrderNo());
            } catch (MessagingException e) {
                log.error("发送工单状态邮件失败: {}", e.getMessage(), e);
            }
        }
    }

    @Async
    public void sendWorkOrderCompletedNotification(Long orderId) {
        WorkOrder workOrder = workOrderMapper.selectById(orderId);
        if (workOrder == null) {
            log.error("工单不存在，无法发送完成通知: orderId={}", orderId);
            return;
        }
        
        Customer customer = customerMapper.selectById(workOrder.getCustomerId());
        if (customer == null) {
            log.error("客户不存在，无法发送完成通知: customerId={}", workOrder.getCustomerId());
            return;
        }
        
        Vehicle vehicle = vehicleMapper.selectById(workOrder.getVehicleId());
        
        if (websocketEnabled && customer.getId() != null) {
            webSocketPushService.pushWorkOrderToCustomer(customer.getId(), orderId, 
                    WorkOrderStatusEnum.COMPLETED.getCode(),
                    "您的工单【" + workOrder.getOrderNo() + "】已完成，请及时支付并取车！");
        }
        
        if (smsEnabled && customer.getPhone() != null && !customer.getPhone().isEmpty()) {
            Map<String, String> smsParams = new HashMap<>();
            smsParams.put("orderNo", workOrder.getOrderNo());
            smsParams.put("plateNumber", vehicle != null ? vehicle.getPlateNumber() : "");
            smsParams.put("totalAmount", workOrder.getActualAmount() != null ? workOrder.getActualAmount().toString() : "0");
            
            smsService.sendSms(customer.getPhone(), SmsTemplateEnum.WORK_ORDER_COMPLETED.getCode(), smsParams);
            log.info("发送工单完成短信: phone={}, orderNo={}", customer.getPhone(), workOrder.getOrderNo());
        }
        
        if (emailEnabled && customer.getEmail() != null && !customer.getEmail().isEmpty()) {
            try {
                Map<String, Object> emailVariables = new HashMap<>();
                emailVariables.put("customerName", customer.getRealName());
                emailVariables.put("orderNo", workOrder.getOrderNo());
                emailVariables.put("plateNumber", vehicle != null ? vehicle.getPlateNumber() : "");
                emailVariables.put("vehicleInfo", 
                        (vehicle != null ? vehicle.getBrand() + " " + vehicle.getModel() : "") 
                                + (vehicle != null && vehicle.getColor() != null ? " " + vehicle.getColor() : ""));
                emailVariables.put("receptionTime", workOrder.getReceptionTime() != null 
                        ? workOrder.getReceptionTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "");
                emailVariables.put("completedTime", workOrder.getCompletedTime() != null 
                        ? workOrder.getCompletedTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "");
                emailVariables.put("materialCost", workOrder.getMaterialCost() != null ? workOrder.getMaterialCost() : BigDecimal.ZERO);
                emailVariables.put("laborCost", workOrder.getLaborCost() != null ? workOrder.getLaborCost() : BigDecimal.ZERO);
                emailVariables.put("totalAmount", workOrder.getActualAmount() != null ? workOrder.getActualAmount() : BigDecimal.ZERO);
                emailVariables.put("discountAmount", BigDecimal.ZERO);
                
                emailService.sendHtmlEmailWithTemplate(
                        customer.getEmail(),
                        "【4S店售后】您的车辆已维修完成",
                        "email/work-order-completed",
                        emailVariables
                );
                log.info("发送工单完成邮件: email={}, orderNo={}", customer.getEmail(), workOrder.getOrderNo());
            } catch (MessagingException e) {
                log.error("发送工单完成邮件失败: {}", e.getMessage(), e);
            }
        }
    }

    @Async
    public void sendInventoryAlertNotification(List<Long> partIds) {
        if (partIds == null || partIds.isEmpty()) {
            return;
        }
        
        List<Map<String, Object>> alertParts = new ArrayList<>();
        for (Long partId : partIds) {
            Part part = partMapper.selectById(partId);
            Inventory inventory = inventoryMapper.selectOne(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Inventory>()
                            .eq(Inventory::getPartId, partId)
                            .eq(Inventory::getDeleted, 0)
            );
            
            if (part != null && inventory != null) {
                if (websocketEnabled) {
                    webSocketPushService.pushInventoryAlert(partId, part.getPartName(), 
                            inventory.getAvailableQuantity(), part.getMinStock());
                }
                
                Map<String, Object> partInfo = new HashMap<>();
                partInfo.put("partCode", part.getPartCode());
                partInfo.put("partName", part.getPartName());
                partInfo.put("currentStock", inventory.getAvailableQuantity());
                partInfo.put("minStock", part.getMinStock());
                alertParts.add(partInfo);
            }
        }
        
        if (alertParts.isEmpty()) {
            return;
        }
        
        List<SysUser> managers = sysUserMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getStatus, 1)
                        .eq(SysUser::getDeleted, 0)
        );
        
        if (smsEnabled) {
            for (SysUser manager : managers) {
                if (manager.getPhone() != null && !manager.getPhone().isEmpty()) {
                    Map<String, String> smsParams = new HashMap<>();
                    smsParams.put("partCount", String.valueOf(alertParts.size()));
                    smsParams.put("partName", alertParts.get(0).get("partName").toString());
                    
                    smsService.sendSms(manager.getPhone(), SmsTemplateEnum.INVENTORY_ALERT.getCode(), smsParams);
                    log.info("发送库存预警短信: phone={}, count={}", manager.getPhone(), alertParts.size());
                }
            }
        }
        
        if (emailEnabled) {
            for (SysUser manager : managers) {
                if (manager.getEmail() != null && !manager.getEmail().isEmpty()) {
                    try {
                        Map<String, Object> emailVariables = new HashMap<>();
                        emailVariables.put("alertParts", alertParts);
                        emailVariables.put("alertTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                        
                        emailService.sendHtmlEmailWithTemplate(
                                manager.getEmail(),
                                "【4S店售后】库存预警通知",
                                "email/inventory-alert",
                                emailVariables
                        );
                        log.info("发送库存预警邮件: email={}, count={}", manager.getEmail(), alertParts.size());
                    } catch (MessagingException e) {
                        log.error("发送库存预警邮件失败: {}", e.getMessage(), e);
                    }
                }
            }
        }
    }

    @Async
    public void sendPurchaseRequestNotification(Long requestId) {
        PurchaseRequest request = null;
        try {
            com.dealership.service.mapper.PurchaseRequestMapper mapper = 
                    (com.dealership.service.mapper.PurchaseRequestMapper) 
                    Class.forName("com.dealership.service.mapper.PurchaseRequestMapper").getDeclaredConstructor().newInstance();
            request = mapper.selectById(requestId);
        } catch (Exception e) {
            log.error("获取采购申请失败: {}", e.getMessage());
            return;
        }
        
        if (request == null) {
            return;
        }
        
        if (websocketEnabled) {
            webSocketPushService.pushPurchaseRequest(
                    requestId, 
                    request.getRequestNo(), 
                    request.getPartName(), 
                    request.getRequestQuantity()
            );
        }
        
        List<SysUser> managers = sysUserMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getStatus, 1)
                        .eq(SysUser::getDeleted, 0)
        );
        
        if (smsEnabled) {
            for (SysUser manager : managers) {
                if (manager.getPhone() != null && !manager.getPhone().isEmpty()) {
                    Map<String, String> smsParams = new HashMap<>();
                    smsParams.put("requestNo", request.getRequestNo());
                    smsParams.put("partName", request.getPartName());
                    smsParams.put("quantity", String.valueOf(request.getRequestQuantity()));
                    
                    smsService.sendSms(manager.getPhone(), SmsTemplateEnum.PURCHASE_REQUEST.getCode(), smsParams);
                    log.info("发送采购申请短信: phone={}, requestNo={}", manager.getPhone(), request.getRequestNo());
                }
            }
        }
        
        if (emailEnabled) {
            for (SysUser manager : managers) {
                if (manager.getEmail() != null && !manager.getEmail().isEmpty()) {
                    try {
                        Map<String, Object> emailVariables = new HashMap<>();
                        emailVariables.put("requestNo", request.getRequestNo());
                        emailVariables.put("requesterName", request.getRequesterName() != null ? request.getRequesterName() : "系统");
                        emailVariables.put("requestTime", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                        emailVariables.put("partCode", request.getPartCode());
                        emailVariables.put("partName", request.getPartName());
                        emailVariables.put("requestQuantity", request.getRequestQuantity());
                        emailVariables.put("currentStock", request.getCurrentStock());
                        emailVariables.put("minStock", request.getMinStock());
                        emailVariables.put("reason", request.getReason());
                        
                        emailService.sendHtmlEmailWithTemplate(
                                manager.getEmail(),
                                "【4S店售后】新采购申请通知",
                                "email/purchase-request",
                                emailVariables
                        );
                        log.info("发送采购申请邮件: email={}, requestNo={}", manager.getEmail(), request.getRequestNo());
                    } catch (MessagingException e) {
                        log.error("发送采购申请邮件失败: {}", e.getMessage(), e);
                    }
                }
            }
        }
    }

    @Async
    public void sendPaymentSuccessNotification(Long orderId, Long billId, BigDecimal amount) {
        WorkOrder workOrder = workOrderMapper.selectById(orderId);
        if (workOrder == null) {
            return;
        }
        
        Customer customer = customerMapper.selectById(workOrder.getCustomerId());
        if (customer == null) {
            return;
        }
        
        if (websocketEnabled) {
            webSocketPushService.pushPaymentSuccess(orderId, billId, amount);
        }
        
        if (smsEnabled && customer.getPhone() != null && !customer.getPhone().isEmpty()) {
            Map<String, String> smsParams = new HashMap<>();
            smsParams.put("orderNo", workOrder.getOrderNo());
            smsParams.put("amount", amount.toString());
            
            smsService.sendSms(customer.getPhone(), SmsTemplateEnum.PAYMENT_SUCCESS.getCode(), smsParams);
            log.info("发送支付成功短信: phone={}, amount={}", customer.getPhone(), amount);
        }
    }

    private String getStatusClass(String status) {
        switch (status) {
            case "PENDING": return "pending";
            case "IN_PROGRESS": return "progress";
            case "PENDING_INSPECTION": return "inspection";
            case "COMPLETED": return "completed";
            default: return "pending";
        }
    }
}
