package com.dealership.service.controller;

import com.dealership.service.common.PageQuery;
import com.dealership.service.common.PageResult;
import com.dealership.service.common.Result;
import com.dealership.service.dto.AddRepairItemsDTO;
import com.dealership.service.dto.PartInventoryVO;
import com.dealership.service.security.UserPrincipal;
import com.dealership.service.service.InventoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Api(tags = "库存管理接口")
@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @ApiOperation("获取配件库存列表")
    @GetMapping("/parts")
    @PreAuthorize("hasRole('PARTS_MANAGER') or hasRole('ADMIN') or hasRole('SUPER_ADMIN') or hasRole('TECHNICIAN')")
    public Result<PageResult<PartInventoryVO>> getPartInventoryList(
            PageQuery query,
            @RequestParam(required = false) String partCode,
            @RequestParam(required = false) String partName,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean lowInventory) {
        PageResult<PartInventoryVO> result = inventoryService.getPartInventoryList(query, partCode, partName, category, lowInventory);
        return Result.success(result);
    }

    @ApiOperation("获取配件库存详情")
    @GetMapping("/parts/{partId}")
    public Result<PartInventoryVO> getPartInventory(@PathVariable Long partId) {
        PartInventoryVO vo = inventoryService.getPartInventory(partId);
        return Result.success(vo);
    }

    @ApiOperation("添加工单实际维修项目和配件")
    @PostMapping("/repair-items")
    @PreAuthorize("hasRole('TECHNICIAN') or hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public Result<Void> addRepairItems(
            @Validated @RequestBody AddRepairItemsDTO dto,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        inventoryService.addRepairItems(dto, userPrincipal.getUserId());
        return Result.success();
    }

    @ApiOperation("配件入库")
    @PostMapping("/inbound")
    @PreAuthorize("hasRole('PARTS_MANAGER') or hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public Result<Void> inbound(
            @RequestParam Long partId,
            @RequestParam Integer quantity,
            @RequestParam BigDecimal unitPrice,
            @RequestParam(required = false) Long purchaseOrderId,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        inventoryService.addInventory(partId, quantity, unitPrice, purchaseOrderId, userPrincipal.getUserId(), null);
        return Result.success();
    }
}
