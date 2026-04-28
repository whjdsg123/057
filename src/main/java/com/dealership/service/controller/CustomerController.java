package com.dealership.service.controller;

import com.dealership.service.common.PageQuery;
import com.dealership.service.common.PageResult;
import com.dealership.service.common.Result;
import com.dealership.service.dto.MonthlyRevenueVO;
import com.dealership.service.dto.TechnicianRankVO;
import com.dealership.service.dto.TopPartVO;
import com.dealership.service.entity.Customer;
import com.dealership.service.entity.Vehicle;
import com.dealership.service.service.CustomerService;
import com.dealership.service.service.ReportService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "客户管理接口")
@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @ApiOperation("创建客户")
    @PostMapping
    @PreAuthorize("hasRole('RECEPTIONIST') or hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public Result<Customer> createCustomer(@RequestBody Customer customer) {
        Customer saved = customerService.createCustomer(customer);
        return Result.success(saved);
    }

    @ApiOperation("获取客户详情")
    @GetMapping("/{id}")
    public Result<Customer> getCustomerById(@PathVariable Long id) {
        Customer customer = customerService.getCustomerById(id);
        return Result.success(customer);
    }

    @ApiOperation("获取客户列表")
    @GetMapping
    public Result<PageResult<Customer>> getCustomerList(
            PageQuery query,
            @RequestParam(required = false) String keyword) {
        PageResult<Customer> result = customerService.getCustomerList(query, keyword);
        return Result.success(result);
    }

    @ApiOperation("根据手机号查询客户")
    @GetMapping("/phone/{phone}")
    public Result<Customer> getCustomerByPhone(@PathVariable String phone) {
        Customer customer = customerService.getCustomerByPhone(phone);
        return Result.success(customer);
    }

    @ApiOperation("添加车辆")
    @PostMapping("/{customerId}/vehicles")
    @PreAuthorize("hasRole('RECEPTIONIST') or hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public Result<Vehicle> createVehicle(@PathVariable Long customerId, @RequestBody Vehicle vehicle) {
        vehicle.setCustomerId(customerId);
        Vehicle saved = customerService.createVehicle(vehicle);
        return Result.success(saved);
    }

    @ApiOperation("获取客户车辆列表")
    @GetMapping("/{customerId}/vehicles")
    public Result<List<Vehicle>> getVehiclesByCustomerId(@PathVariable Long customerId) {
        List<Vehicle> vehicles = customerService.getVehiclesByCustomerId(customerId);
        return Result.success(vehicles);
    }

    @ApiOperation("获取车辆详情")
    @GetMapping("/vehicles/{id}")
    public Result<Vehicle> getVehicleById(@PathVariable Long id) {
        Vehicle vehicle = customerService.getVehicleById(id);
        return Result.success(vehicle);
    }
}

@Api(tags = "报表统计接口")
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
class ReportController {

    private final ReportService reportService;

    @ApiOperation("获取月度营收报表")
    @GetMapping("/monthly-revenue")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public Result<List<MonthlyRevenueVO>> getMonthlyRevenue(@RequestParam(required = false) Integer year) {
        List<MonthlyRevenueVO> list = reportService.getMonthlyRevenue(year);
        return Result.success(list);
    }

    @ApiOperation("获取最常用配件TOP10")
    @GetMapping("/top-parts")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or hasRole('PARTS_MANAGER')")
    public Result<List<TopPartVO>> getTopUsedParts(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        List<TopPartVO> list = reportService.getTopUsedParts(year, month, limit);
        return Result.success(list);
    }

    @ApiOperation("获取技师接单量排行")
    @GetMapping("/technician-rank")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public Result<List<TechnicianRankVO>> getTechnicianRank(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        List<TechnicianRankVO> list = reportService.getTechnicianRank(year, month);
        return Result.success(list);
    }
}
