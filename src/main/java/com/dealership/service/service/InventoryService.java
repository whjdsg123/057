package com.dealership.service.service;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dealership.service.common.BusinessException;
import com.dealership.service.common.PageQuery;
import com.dealership.service.common.PageResult;
import com.dealership.service.dto.AddRepairItemsDTO;
import com.dealership.service.dto.PartInventoryVO;
import com.dealership.service.entity.*;
import com.dealership.service.enums.InventorySubTypeEnum;
import com.dealership.service.enums.InventoryTypeEnum;
import com.dealership.service.enums.PurchaseRequestStatusEnum;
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
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryMapper inventoryMapper;
    private final InventoryRecordMapper inventoryRecordMapper;
    private final PartMapper partMapper;
    private final WorkOrderPartMapper workOrderPartMapper;
    private final WorkOrderRepairItemMapper repairItemMapper;
    private final WorkOrderMapper workOrderMapper;
    private final PurchaseRequestMapper purchaseRequestMapper;
    private final InventoryAlertMapper inventoryAlertMapper;
    private final SysUserMapper sysUserMapper;
    private final NotificationService notificationService;

    @Transactional(rollbackFor = Exception.class)
    public void addRepairItems(AddRepairItemsDTO dto, Long technicianId) {
        WorkOrder workOrder = workOrderMapper.selectById(dto.getOrderId());
        if (workOrder == null || workOrder.getDeleted() == 1) {
            throw new BusinessException("工单不存在");
        }

        SysUser technician = sysUserMapper.selectById(technicianId);
        String technicianName = technician != null ? technician.getRealName() : null;

        BigDecimal totalMaterialCost = workOrder.getMaterialCost() != null ? workOrder.getMaterialCost() : BigDecimal.ZERO;
        BigDecimal totalLaborCost = workOrder.getLaborCost() != null ? workOrder.getLaborCost() : BigDecimal.ZERO;

        if (!CollectionUtils.isEmpty(dto.getRepairItems())) {
            for (AddRepairItemsDTO.RepairItemDTO itemDto : dto.getRepairItems()) {
                WorkOrderRepairItem item = new WorkOrderRepairItem();
                item.setOrderId(dto.getOrderId());
                item.setItemDictId(itemDto.getItemDictId());
                item.setItemName(itemDto.getItemName());
                item.setItemType(2);
                item.setLaborHours(itemDto.getLaborHours());
                item.setLaborPrice(itemDto.getLaborPrice());
                item.setQuantity(itemDto.getQuantity() != null ? itemDto.getQuantity() : 1);
                item.setTechnicianId(technicianId);
                item.setTechnicianName(technicianName);

                BigDecimal laborAmount = itemDto.getLaborHours() != null && itemDto.getLaborPrice() != null
                        ? itemDto.getLaborHours().multiply(itemDto.getLaborPrice())
                        : BigDecimal.ZERO;
                item.setLaborAmount(laborAmount);
                item.setTotalAmount(laborAmount);

                repairItemMapper.insert(item);
                totalLaborCost = totalLaborCost.add(laborAmount);
            }
        }

        if (!CollectionUtils.isEmpty(dto.getParts())) {
            for (AddRepairItemsDTO.PartDTO partDto : dto.getParts()) {
                Part part = partMapper.selectById(partDto.getPartId());
                if (part == null || part.getDeleted() == 1) {
                    throw new BusinessException("配件不存在: " + partDto.getPartId());
                }

                Inventory inventory = inventoryMapper.selectByPartIdForUpdate(partDto.getPartId(), 1L);
                if (inventory == null) {
                    throw new BusinessException("配件库存不存在: " + part.getPartName());
                }

                if (inventory.getAvailableQuantity() < partDto.getQuantity()) {
                    createPurchaseRequest(part, partDto.getQuantity(), inventory.getAvailableQuantity(), dto.getOrderId(), technicianId);
                    throw new BusinessException("配件库存不足: " + part.getPartName() + "，当前库存: " + inventory.getAvailableQuantity() + "，已生成采购申请");
                }

                deductInventory(part, inventory, partDto.getQuantity(), dto.getOrderId(), technicianId, technicianName);

                WorkOrderPart workOrderPart = new WorkOrderPart();
                workOrderPart.setOrderId(dto.getOrderId());
                workOrderPart.setPartId(part.getId());
                workOrderPart.setPartCode(part.getPartCode());
                workOrderPart.setPartName(part.getPartName());
                workOrderPart.setSpecification(part.getSpecification());
                workOrderPart.setQuantity(partDto.getQuantity());
                workOrderPart.setUnitPrice(part.getRetailPrice());
                workOrderPart.setTotalAmount(part.getRetailPrice().multiply(BigDecimal.valueOf(partDto.getQuantity())));
                workOrderPartMapper.insert(workOrderPart);

                totalMaterialCost = totalMaterialCost.add(workOrderPart.getTotalAmount());
            }
        }

        workOrder.setMaterialCost(totalMaterialCost);
        workOrder.setLaborCost(totalLaborCost);
        workOrder.setActualAmount(totalMaterialCost.add(totalLaborCost));
        workOrderMapper.updateById(workOrder);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deductInventory(Part part, Inventory inventory, Integer quantity, Long orderId, Long operatorId, String operatorName) {
        int updateCount = inventoryMapper.updateQuantity(inventory.getId(), -quantity);
        if (updateCount == 0) {
            throw new BusinessException("扣减库存失败");
        }

        InventoryRecord record = new InventoryRecord();
        record.setRecordNo(generateRecordNo());
        record.setPartId(part.getId());
        record.setOrderId(orderId);
        record.setType(InventoryTypeEnum.OUT.getCode());
        record.setSubType(InventorySubTypeEnum.USE.getCode());
        record.setQuantity(quantity);
        record.setBeforeQuantity(inventory.getQuantity());
        record.setAfterQuantity(inventory.getQuantity() - quantity);
        record.setUnitPrice(part.getRetailPrice());
        record.setTotalAmount(part.getRetailPrice().multiply(BigDecimal.valueOf(quantity)));
        record.setOperatorId(operatorId);
        record.setOperatorName(operatorName);
        record.setRemark("工单配件耗用");
        inventoryRecordMapper.insert(record);

        checkInventoryAlert(part, inventory.getQuantity() - quantity);
    }

    @Transactional(rollbackFor = Exception.class)
    public void addInventory(Long partId, Integer quantity, BigDecimal unitPrice, Long purchaseOrderId, Long operatorId, String operatorName) {
        Part part = partMapper.selectById(partId);
        if (part == null || part.getDeleted() == 1) {
            throw new BusinessException("配件不存在");
        }

        Inventory inventory = inventoryMapper.selectOne(
                new LambdaQueryWrapper<Inventory>()
                        .eq(Inventory::getPartId, partId)
                        .eq(Inventory::getWarehouseId, 1L)
                        .eq(Inventory::getDeleted, 0)
        );

        if (inventory == null) {
            inventory = new Inventory();
            inventory.setPartId(partId);
            inventory.setWarehouseId(1L);
            inventory.setQuantity(quantity);
            inventory.setLockedQuantity(0);
            inventory.setAvailableQuantity(quantity);
            inventory.setLastInTime(LocalDateTime.now());
            inventoryMapper.insert(inventory);

            InventoryRecord record = new InventoryRecord();
            record.setRecordNo(generateRecordNo());
            record.setPartId(partId);
            record.setPurchaseOrderId(purchaseOrderId);
            record.setType(InventoryTypeEnum.IN.getCode());
            record.setSubType(InventorySubTypeEnum.PURCHASE.getCode());
            record.setQuantity(quantity);
            record.setBeforeQuantity(0);
            record.setAfterQuantity(quantity);
            record.setUnitPrice(unitPrice);
            record.setTotalAmount(unitPrice.multiply(BigDecimal.valueOf(quantity)));
            record.setOperatorId(operatorId);
            record.setOperatorName(operatorName);
            record.setRemark("采购入库");
            inventoryRecordMapper.insert(record);
        } else {
            int beforeQuantity = inventory.getQuantity();
            int updateCount = inventoryMapper.updateQuantity(inventory.getId(), quantity);
            if (updateCount == 0) {
                throw new BusinessException("增加库存失败");
            }

            InventoryRecord record = new InventoryRecord();
            record.setRecordNo(generateRecordNo());
            record.setPartId(partId);
            record.setPurchaseOrderId(purchaseOrderId);
            record.setType(InventoryTypeEnum.IN.getCode());
            record.setSubType(InventorySubTypeEnum.PURCHASE.getCode());
            record.setQuantity(quantity);
            record.setBeforeQuantity(beforeQuantity);
            record.setAfterQuantity(beforeQuantity + quantity);
            record.setUnitPrice(unitPrice);
            record.setTotalAmount(unitPrice.multiply(BigDecimal.valueOf(quantity)));
            record.setOperatorId(operatorId);
            record.setOperatorName(operatorName);
            record.setRemark("采购入库");
            inventoryRecordMapper.insert(record);
        }
    }

    private void createPurchaseRequest(Part part, Integer requestQuantity, Integer currentStock, Long orderId, Long operatorId) {
        PurchaseRequest request = new PurchaseRequest();
        request.setRequestNo(generateRequestNo());
        request.setPartId(part.getId());
        request.setPartCode(part.getPartCode());
        request.setPartName(part.getPartName());
        request.setRequestQuantity(requestQuantity);
        request.setCurrentStock(currentStock);
        request.setMinStock(part.getMinStock());
        request.setReason("工单配件耗用，库存不足");
        request.setOrderId(orderId);
        request.setStatus(PurchaseRequestStatusEnum.PENDING.getCode());
        request.setRequesterId(operatorId);
        
        SysUser operator = sysUserMapper.selectById(operatorId);
        if (operator != null) {
            request.setRequesterName(operator.getRealName());
        }
        
        purchaseRequestMapper.insert(request);
        
        notificationService.sendPurchaseRequestNotification(request.getId());
    }

    private void checkInventoryAlert(Part part, Integer currentQuantity) {
        if (currentQuantity <= part.getMinStock()) {
            InventoryAlert existAlert = inventoryAlertMapper.selectOne(
                    new LambdaQueryWrapper<InventoryAlert>()
                            .eq(InventoryAlert::getPartId, part.getId())
                            .eq(InventoryAlert::getStatus, 0)
            );

            if (existAlert == null) {
                InventoryAlert alert = new InventoryAlert();
                alert.setPartId(part.getId());
                alert.setPartCode(part.getPartCode());
                alert.setPartName(part.getPartName());
                alert.setCurrentQuantity(currentQuantity);
                alert.setMinStock(part.getMinStock());
                alert.setAlertType(1);
                alert.setStatus(0);
                inventoryAlertMapper.insert(alert);
                log.warn("库存预警: 配件{}({}) 当前库存{} 低于最低库存{}", 
                        part.getPartName(), part.getPartCode(), currentQuantity, part.getMinStock());
                
                notificationService.sendInventoryAlertNotification(Collections.singletonList(part.getId()));
            }
        }
    }

    public PageResult<PartInventoryVO> getPartInventoryList(PageQuery query, String partCode, String partName, String category, Boolean lowInventory) {
        Page<Inventory> page = new Page<>(query.getCurrent(), query.getSize());
        
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<Inventory>()
                .eq(Inventory::getDeleted, 0)
                .eq(Inventory::getWarehouseId, 1L);

        Page<Inventory> result = inventoryMapper.selectPage(page, wrapper);

        List<PartInventoryVO> voList = new ArrayList<>();
        for (Inventory inventory : result.getRecords()) {
            Part part = partMapper.selectById(inventory.getPartId());
            if (part != null && part.getDeleted() == 0) {
                if (partCode != null && !partCode.isEmpty() && !part.getPartCode().contains(partCode)) {
                    continue;
                }
                if (partName != null && !partName.isEmpty() && !part.getPartName().contains(partName)) {
                    continue;
                }
                if (category != null && !category.isEmpty() && !category.equals(part.getCategory())) {
                    continue;
                }
                if (lowInventory != null && lowInventory && inventory.getAvailableQuantity() > part.getMinStock()) {
                    continue;
                }

                PartInventoryVO vo = new PartInventoryVO();
                vo.setId(inventory.getId());
                vo.setPartId(inventory.getPartId());
                vo.setPartCode(part.getPartCode());
                vo.setPartName(part.getPartName());
                vo.setCategory(part.getCategory());
                vo.setBrand(part.getBrand());
                vo.setSpecification(part.getSpecification());
                vo.setUnit(part.getUnit());
                vo.setRetailPrice(part.getRetailPrice());
                vo.setCostPrice(part.getCostPrice());
                vo.setMinStock(part.getMinStock());
                vo.setQuantity(inventory.getQuantity());
                vo.setLockedQuantity(inventory.getLockedQuantity());
                vo.setAvailableQuantity(inventory.getAvailableQuantity());
                vo.setLastInTime(inventory.getLastInTime());
                vo.setLastOutTime(inventory.getLastOutTime());
                voList.add(vo);
            }
        }

        return new PageResult<>(
                voList,
                (long) voList.size(),
                result.getSize(),
                result.getCurrent()
        );
    }

    public PartInventoryVO getPartInventory(Long partId) {
        Part part = partMapper.selectById(partId);
        if (part == null || part.getDeleted() == 1) {
            throw new BusinessException("配件不存在");
        }

        Inventory inventory = inventoryMapper.selectOne(
                new LambdaQueryWrapper<Inventory>()
                        .eq(Inventory::getPartId, partId)
                        .eq(Inventory::getWarehouseId, 1L)
                        .eq(Inventory::getDeleted, 0)
        );

        PartInventoryVO vo = new PartInventoryVO();
        vo.setPartId(part.getId());
        vo.setPartCode(part.getPartCode());
        vo.setPartName(part.getPartName());
        vo.setCategory(part.getCategory());
        vo.setBrand(part.getBrand());
        vo.setSpecification(part.getSpecification());
        vo.setUnit(part.getUnit());
        vo.setRetailPrice(part.getRetailPrice());
        vo.setCostPrice(part.getCostPrice());
        vo.setMinStock(part.getMinStock());

        if (inventory != null) {
            vo.setId(inventory.getId());
            vo.setQuantity(inventory.getQuantity());
            vo.setLockedQuantity(inventory.getLockedQuantity());
            vo.setAvailableQuantity(inventory.getAvailableQuantity());
            vo.setLastInTime(inventory.getLastInTime());
            vo.setLastOutTime(inventory.getLastOutTime());
        } else {
            vo.setQuantity(0);
            vo.setLockedQuantity(0);
            vo.setAvailableQuantity(0);
        }

        return vo;
    }

    private String generateRecordNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%04d", (int) (Math.random() * 10000));
        return "IR" + dateStr + random;
    }

    private String generateRequestNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.format("%04d", (int) (Math.random() * 10000));
        return "PR" + dateStr + random;
    }
}
