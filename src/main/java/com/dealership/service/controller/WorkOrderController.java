package com.dealership.service.controller;

import com.dealership.service.common.PageQuery;
import com.dealership.service.common.PageResult;
import com.dealership.service.common.Result;
import com.dealership.service.dto.CreateWorkOrderDTO;
import com.dealership.service.dto.WorkOrderDetailVO;
import com.dealership.service.entity.WorkOrder;
import com.dealership.service.security.UserPrincipal;
import com.dealership.service.service.WorkOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Api(tags = "工单管理接口")
@RestController
@RequestMapping("/api/work-orders")
@RequiredArgsConstructor
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    @ApiOperation("创建工单")
    @PostMapping
    @PreAuthorize("hasRole('RECEPTIONIST') or hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public Result<WorkOrder> createWorkOrder(
            @Validated @RequestBody CreateWorkOrderDTO dto,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        WorkOrder workOrder = workOrderService.createWorkOrder(dto, userPrincipal.getUserId());
        return Result.success(workOrder);
    }

    @ApiOperation("获取工单详情")
    @GetMapping("/{id}")
    public Result<WorkOrderDetailVO> getWorkOrderDetail(@PathVariable Long id) {
        WorkOrderDetailVO vo = workOrderService.getWorkOrderDetail(id);
        return Result.success(vo);
    }

    @ApiOperation("获取工单列表")
    @GetMapping
    public Result<PageResult<WorkOrder>> getWorkOrderList(
            PageQuery query,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long technicianId,
            @RequestParam(required = false) String status) {
        PageResult<WorkOrder> result = workOrderService.getWorkOrderList(query, customerId, technicianId, status);
        return Result.success(result);
    }

    @ApiOperation("技师接单")
    @PostMapping("/{id}/take")
    @PreAuthorize("hasRole('TECHNICIAN') or hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public Result<Void> takeOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        workOrderService.takeOrder(id, userPrincipal.getUserId());
        return Result.success();
    }

    @ApiOperation("提交质检")
    @PostMapping("/{id}/inspection")
    @PreAuthorize("hasRole('TECHNICIAN') or hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public Result<Void> startInspection(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        workOrderService.startInspection(id, userPrincipal.getUserId());
        return Result.success();
    }

    @ApiOperation("完成工单（质检通过）")
    @PostMapping("/{id}/complete")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public Result<Void> completeOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        workOrderService.completeOrder(id, userPrincipal.getUserId());
        return Result.success();
    }
}
