package com.dealership.service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dealership.service.entity.*;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CustomerMapper extends BaseMapper<Customer> {
}

@Mapper
public interface VehicleMapper extends BaseMapper<Vehicle> {
}

@Mapper
public interface WorkOrderStatusLogMapper extends BaseMapper<WorkOrderStatusLog> {
}

@Mapper
public interface RepairItemDictMapper extends BaseMapper<RepairItemDict> {
}

@Mapper
public interface WorkOrderRepairItemMapper extends BaseMapper<WorkOrderRepairItem> {
}

@Mapper
public interface PartMapper extends BaseMapper<Part> {
}

@Mapper
public interface InventoryRecordMapper extends BaseMapper<InventoryRecord> {
}

@Mapper
public interface PurchaseRequestMapper extends BaseMapper<PurchaseRequest> {
}

@Mapper
public interface PurchaseOrderMapper extends BaseMapper<PurchaseOrder> {
}

@Mapper
public interface PurchaseOrderItemMapper extends BaseMapper<PurchaseOrderItem> {
}

@Mapper
public interface InventoryAlertMapper extends BaseMapper<InventoryAlert> {
}

@Mapper
public interface BillMapper extends BaseMapper<Bill> {
}

@Mapper
public interface PaymentRecordMapper extends BaseMapper<PaymentRecord> {
}

@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {
}

@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {
}

@Mapper
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {
}
