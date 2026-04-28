package com.dealership.service.service;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dealership.service.common.BusinessException;
import com.dealership.service.common.PageQuery;
import com.dealership.service.common.PageResult;
import com.dealership.service.dto.CreateWorkOrderDTO;
import com.dealership.service.dto.WorkOrderDetailVO;
import com.dealership.service.entity.*;
import com.dealership.service.enums.WorkOrderStatusEnum;
import com.dealership.service.mapper.*;
import com.dealership.service.notification.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkOrderService {

    private final WorkOrderMapper workOrderMapper;
    private final WorkOrderStatusLogMapper statusLogMapper;
    private final WorkOrderRepairItemMapper repairItemMapper;
    private final WorkOrderPartMapper workOrderPartMapper;
    private final CustomerMapper customerMapper;
    private final VehicleMapper vehicleMapper;
    private final SysUserMapper sysUserMapper;
    private final BillMapper billMapper;
    private final InventoryService inventoryService;
    private final NotificationService notificationService;

    @Transactional(rollbackFor = Exception.class)
    public WorkOrder createWorkOrder(CreateWorkOrderDTO dto, Long receptionistId) {
        Customer customer = customerMapper.selectById(dto.getCustomerId());
        if (customer == null || customer.getDeleted() == 1) {
            throw new BusinessException("客户不存在");
        }

        Vehicle vehicle = vehicleMapper.selectById(dto.getVehicleId());
        if (vehicle == null || vehicle.getDeleted() == 1) {
            throw new BusinessException("车辆不存在");
        }

        if (!vehicle.getCustomerId().equals(dto.getCustomerId())) {
            throw new BusinessException("车辆不属于该客户");
        }

        WorkOrder workOrder = new WorkOrder();
        workOrder.setOrderNo(generateOrderNo());
        workOrder.setCustomerId(dto.getCustomerId());
        workOrder.setVehicleId(dto.getVehicleId());
        workOrder.setReceptionistId(receptionistId);
        workOrder.setStatus(WorkOrderStatusEnum.PENDING.getCode());
        workOrder.setFaultDescription(dto.getFaultDescription());
        workOrder.setRemark(dto.getRemark());
        workOrder.setEstimatedAmount(BigDecimal.ZERO);
        workOrder.setActualAmount(BigDecimal.ZERO);
        workOrder.setMaterialCost(BigDecimal.ZERO);
        workOrder.setLaborCost(BigDecimal.ZERO);
        workOrder.setReceptionTime(LocalDateTime.now());

        BigDecimal estimatedAmount = BigDecimal.ZERO;
        if (!CollectionUtils.isEmpty(dto.getEstimatedItems())) {
            for (CreateWorkOrderDTO.RepairItemDTO itemDto : dto.getEstimatedItems()) {
                BigDecimal itemAmount = itemDto.getUnitPrice() != null
                        ? itemDto.getUnitPrice().multiply(BigDecimal.valueOf(itemDto.getQuantity() != null ? itemDto.getQuantity() : 1))
                        : BigDecimal.ZERO;
                BigDecimal laborAmount = itemDto.getLaborHours() != null && itemDto.getLaborPrice() != null
                        ? itemDto.getLaborHours().multiply(itemDto.getLaborPrice())
                        : BigDecimal.ZERO;
                estimatedAmount = estimatedAmount.add(itemAmount).add(laborAmount);
            }
        }
        workOrder.setEstimatedAmount(estimatedAmount);

        workOrderMapper.insert(workOrder);

        if (!CollectionUtils.isEmpty(dto.getEstimatedItems())) {
            for (CreateWorkOrderDTO.RepairItemDTO itemDto : dto.getEstimatedItems()) {
                WorkOrderRepairItem item = new WorkOrderRepairItem();
                item.setOrderId(workOrder.getId());
                item.setItemDictId(itemDto.getItemDictId());
                item.setItemName(itemDto.getItemName());
                item.setItemType(1);
                item.setLaborHours(itemDto.getLaborHours());
                item.setLaborPrice(itemDto.getLaborPrice());
                item.setQuantity(itemDto.getQuantity() != null ? itemDto.getQuantity() : 1);
                item.setUnitPrice(itemDto.getUnitPrice());
                
                BigDecimal laborAmount = itemDto.getLaborHours() != null && itemDto.getLaborPrice() != null
                        ? itemDto.getLaborHours().multiply(itemDto.getLaborPrice())
                        : BigDecimal.ZERO;
                item.setLaborAmount(laborAmount);
                
                BigDecimal totalAmount = itemDto.getUnitPrice() != null
                        ? itemDto.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
                        : BigDecimal.ZERO;
                item.setTotalAmount(totalAmount);
                
                repairItemMapper.insert(item);
            }
        }

        saveStatusLog(workOrder.getId(), null, WorkOrderStatusEnum.PENDING.getCode(), receptionistId, null, "创建工单");

        return workOrder;
    }

    @Transactional(rollbackFor = Exception.class)
    public void takeOrder(Long orderId, Long technicianId) {
        WorkOrder workOrder = workOrderMapper.selectById(orderId);
        if (workOrder == null || workOrder.getDeleted() == 1) {
            throw new BusinessException("工单不存在");
        }

        if (!WorkOrderStatusEnum.PENDING.getCode().equals(workOrder.getStatus())) {
            throw new BusinessException("当前工单状态不可接单");
        }

        String oldStatus = workOrder.getStatus();
        workOrder.setStatus(WorkOrderStatusEnum.IN_PROGRESS.getCode());
        workOrder.setTechnicianId(technicianId);
        workOrder.setStartTime(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);

        SysUser technician = sysUserMapper.selectById(technicianId);
        saveStatusLog(orderId, oldStatus, WorkOrderStatusEnum.IN_PROGRESS.getCode(), technicianId,
                technician != null ? technician.getRealName() : null, "技师接单");
        
        notificationService.sendWorkOrderStatusNotification(orderId, oldStatus, WorkOrderStatusEnum.IN_PROGRESS.getCode());
    }

    @Transactional(rollbackFor = Exception.class)
    public void startInspection(Long orderId, Long operatorId) {
        WorkOrder workOrder = workOrderMapper.selectById(orderId);
        if (workOrder == null || workOrder.getDeleted() == 1) {
            throw new BusinessException("工单不存在");
        }

        if (!WorkOrderStatusEnum.IN_PROGRESS.getCode().equals(workOrder.getStatus())) {
            throw new BusinessException("当前工单状态不可提交质检");
        }

        String oldStatus = workOrder.getStatus();
        workOrder.setStatus(WorkOrderStatusEnum.PENDING_INSPECTION.getCode());
        workOrder.setPendingInspectionTime(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);

        saveStatusLog(orderId, oldStatus, WorkOrderStatusEnum.PENDING_INSPECTION.getCode(), operatorId, null, "提交质检");
        
        notificationService.sendWorkOrderStatusNotification(orderId, oldStatus, WorkOrderStatusEnum.PENDING_INSPECTION.getCode());
    }

    @Transactional(rollbackFor = Exception.class)
    public void completeOrder(Long orderId, Long operatorId) {
        WorkOrder workOrder = workOrderMapper.selectById(orderId);
        if (workOrder == null || workOrder.getDeleted() == 1) {
            throw new BusinessException("工单不存在");
        }

        if (!WorkOrderStatusEnum.PENDING_INSPECTION.getCode().equals(workOrder.getStatus())) {
            throw new BusinessException("当前工单状态不可完成");
        }

        String oldStatus = workOrder.getStatus();
        workOrder.setStatus(WorkOrderStatusEnum.COMPLETED.getCode());
        workOrder.setCompletedTime(LocalDateTime.now());
        workOrderMapper.updateById(workOrder);

        saveStatusLog(orderId, oldStatus, WorkOrderStatusEnum.COMPLETED.getCode(), operatorId, null, "质检通过，工单完成");

        createBill(workOrder);
        
        notificationService.sendWorkOrderCompletedNotification(orderId);
    }

    private void createBill(WorkOrder workOrder) {
        Bill bill = new Bill();
        bill.setBillNo(generateBillNo());
        bill.setOrderId(workOrder.getId());
        bill.setCustomerId(workOrder.getCustomerId());
        bill.setMaterialCost(workOrder.getMaterialCost() != null ? workOrder.getMaterialCost() : BigDecimal.ZERO);
        bill.setLaborCost(workOrder.getLaborCost() != null ? workOrder.getLaborCost() : BigDecimal.ZERO);
        bill.setDiscountAmount(BigDecimal.ZERO);
        bill.setTotalAmount(workOrder.getActualAmount() != null ? workOrder.getActualAmount() : BigDecimal.ZERO);
        bill.setPaidAmount(BigDecimal.ZERO);
        bill.setStatus("PENDING");
        billMapper.insert(bill);
    }

    public WorkOrderDetailVO getWorkOrderDetail(Long orderId) {
        WorkOrder workOrder = workOrderMapper.selectById(orderId);
        if (workOrder == null || workOrder.getDeleted() == 1) {
            throw new BusinessException("工单不存在");
        }

        WorkOrderDetailVO vo = new WorkOrderDetailVO();
        vo.setId(workOrder.getId());
        vo.setOrderNo(workOrder.getOrderNo());
        vo.setCustomerId(workOrder.getCustomerId());
        vo.setVehicleId(workOrder.getVehicleId());
        vo.setReceptionistId(workOrder.getReceptionistId());
        vo.setTechnicianId(workOrder.getTechnicianId());
        vo.setStatus(workOrder.getStatus());
        vo.setStatusDesc(WorkOrderStatusEnum.getByCode(workOrder.getStatus()) != null 
                ? WorkOrderStatusEnum.getByCode(workOrder.getStatus()).getDesc() : "");
        vo.setFaultDescription(workOrder.getFaultDescription());
        vo.setEstimatedAmount(workOrder.getEstimatedAmount());
        vo.setActualAmount(workOrder.getActualAmount());
        vo.setMaterialCost(workOrder.getMaterialCost());
        vo.setLaborCost(workOrder.getLaborCost());
        vo.setReceptionTime(workOrder.getReceptionTime());
        vo.setStartTime(workOrder.getStartTime());
        vo.setCompletedTime(workOrder.getCompletedTime());
        vo.setRemark(workOrder.getRemark());

        Customer customer = customerMapper.selectById(workOrder.getCustomerId());
        if (customer != null) {
            vo.setCustomerName(customer.getRealName());
            vo.setCustomerPhone(customer.getPhone());
        }

        Vehicle vehicle = vehicleMapper.selectById(workOrder.getVehicleId());
        if (vehicle != null) {
            vo.setPlateNumber(vehicle.getPlateNumber());
            vo.setBrand(vehicle.getBrand());
            vo.setModel(vehicle.getModel());
        }

        SysUser receptionist = sysUserMapper.selectById(workOrder.getReceptionistId());
        if (receptionist != null) {
            vo.setReceptionistName(receptionist.getRealName());
        }

        if (workOrder.getTechnicianId() != null) {
            SysUser technician = sysUserMapper.selectById(workOrder.getTechnicianId());
            if (technician != null) {
                vo.setTechnicianName(technician.getRealName());
            }
        }

        List<WorkOrderRepairItem> estimatedItems = repairItemMapper.selectList(
                new LambdaQueryWrapper<WorkOrderRepairItem>()
                        .eq(WorkOrderRepairItem::getOrderId, orderId)
                        .eq(WorkOrderRepairItem::getItemType, 1)
                        .eq(WorkOrderRepairItem::getDeleted, 0)
        );
        vo.setEstimatedItems(convertToRepairItemVOList(estimatedItems));

        List<WorkOrderRepairItem> actualItems = repairItemMapper.selectList(
                new LambdaQueryWrapper<WorkOrderRepairItem>()
                        .eq(WorkOrderRepairItem::getOrderId, orderId)
                        .eq(WorkOrderRepairItem::getItemType, 2)
                        .eq(WorkOrderRepairItem::getDeleted, 0)
        );
        vo.setActualItems(convertToRepairItemVOList(actualItems));

        List<WorkOrderPart> parts = workOrderPartMapper.selectList(
                new LambdaQueryWrapper<WorkOrderPart>()
                        .eq(WorkOrderPart::getOrderId, orderId)
                        .eq(WorkOrderPart::getDeleted, 0)
        );
        vo.setUsedParts(convertToUsedPartVOList(parts));

        Bill bill = billMapper.selectOne(
                new LambdaQueryWrapper<Bill>()
                        .eq(Bill::getOrderId, orderId)
                        .eq(Bill::getDeleted, 0)
        );
        if (bill != null) {
            WorkOrderDetailVO.BillVO billVO = new WorkOrderDetailVO.BillVO();
            billVO.setId(bill.getId());
            billVO.setBillNo(bill.getBillNo());
            billVO.setMaterialCost(bill.getMaterialCost());
            billVO.setLaborCost(bill.getLaborCost());
            billVO.setDiscountAmount(bill.getDiscountAmount());
            billVO.setTotalAmount(bill.getTotalAmount());
            billVO.setPaidAmount(bill.getPaidAmount());
            billVO.setStatus(bill.getStatus());
            vo.setBill(billVO);
        }

        return vo;
    }

    public PageResult<WorkOrder> getWorkOrderList(PageQuery query, Long customerId, Long technicianId, String status) {
        Page<WorkOrder> page = new Page<>(query.getCurrent(), query.getSize());
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<WorkOrder>()
                .eq(WorkOrder::getDeleted, 0)
                .orderByDesc(WorkOrder::getCreatedTime);

        if (customerId != null) {
            wrapper.eq(WorkOrder::getCustomerId, customerId);
        }
        if (technicianId != null) {
            wrapper.eq(WorkOrder::getTechnicianId, technicianId);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(WorkOrder::getStatus, status);
        }

        Page<WorkOrder> result = workOrderMapper.selectPage(page, wrapper);
        return new PageResult<>(
                result.getRecords(),
                result.getTotal(),
                result.getSize(),
                result.getCurrent()
        );
    }

    private String generateOrderNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%04d", (int) (Math.random() * 10000));
        return "WO" + dateStr + random;
    }

    private String generateBillNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%04d", (int) (Math.random() * 10000));
        return "BL" + dateStr + random;
    }

    private void saveStatusLog(Long orderId, String fromStatus, String toStatus, Long operatorId, String operatorName, String remark) {
        WorkOrderStatusLog log = new WorkOrderStatusLog();
        log.setOrderId(orderId);
        log.setFromStatus(fromStatus);
        log.setToStatus(toStatus);
        log.setOperatorId(operatorId);
        log.setOperatorName(operatorName);
        log.setRemark(remark);
        log.setCreatedTime(LocalDateTime.now());
        statusLogMapper.insert(log);
    }

    private List<WorkOrderDetailVO.RepairItemVO> convertToRepairItemVOList(List<WorkOrderRepairItem> items) {
        if (CollectionUtils.isEmpty(items)) {
            return new ArrayList<>();
        }
        return items.stream().map(item -> {
            WorkOrderDetailVO.RepairItemVO vo = new WorkOrderDetailVO.RepairItemVO();
            vo.setId(item.getId());
            vo.setItemName(item.getItemName());
            vo.setLaborHours(item.getLaborHours());
            vo.setLaborPrice(item.getLaborPrice());
            vo.setLaborAmount(item.getLaborAmount());
            vo.setQuantity(item.getQuantity());
            vo.setUnitPrice(item.getUnitPrice());
            vo.setTotalAmount(item.getTotalAmount());
            return vo;
        }).collect(Collectors.toList());
    }

    private List<WorkOrderDetailVO.UsedPartVO> convertToUsedPartVOList(List<WorkOrderPart> parts) {
        if (CollectionUtils.isEmpty(parts)) {
            return new ArrayList<>();
        }
        return parts.stream().map(p -> {
            WorkOrderDetailVO.UsedPartVO vo = new WorkOrderDetailVO.UsedPartVO();
            vo.setId(p.getId());
            vo.setPartId(p.getPartId());
            vo.setPartCode(p.getPartCode());
            vo.setPartName(p.getPartName());
            vo.setSpecification(p.getSpecification());
            vo.setQuantity(p.getQuantity());
            vo.setUnitPrice(p.getUnitPrice());
            vo.setTotalAmount(p.getTotalAmount());
            return vo;
        }).collect(Collectors.toList());
    }
}
