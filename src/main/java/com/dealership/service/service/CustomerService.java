package com.dealership.service.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dealership.service.common.BusinessException;
import com.dealership.service.common.PageQuery;
import com.dealership.service.common.PageResult;
import com.dealership.service.entity.Customer;
import com.dealership.service.entity.Vehicle;
import com.dealership.service.mapper.CustomerMapper;
import com.dealership.service.mapper.VehicleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerMapper customerMapper;
    private final VehicleMapper vehicleMapper;

    @Transactional(rollbackFor = Exception.class)
    public Customer createCustomer(Customer customer) {
        Customer existCustomer = customerMapper.selectOne(
                new LambdaQueryWrapper<Customer>()
                        .eq(Customer::getPhone, customer.getPhone())
                        .eq(Customer::getDeleted, 0)
        );
        if (existCustomer != null) {
            throw new BusinessException("手机号已存在");
        }

        customer.setDeleted(0);
        customer.setCreatedTime(LocalDateTime.now());
        customer.setUpdatedTime(LocalDateTime.now());
        customerMapper.insert(customer);
        return customer;
    }

    public Customer getCustomerById(Long id) {
        Customer customer = customerMapper.selectById(id);
        if (customer == null || customer.getDeleted() == 1) {
            throw new BusinessException("客户不存在");
        }
        return customer;
    }

    public Customer getCustomerByPhone(String phone) {
        return customerMapper.selectOne(
                new LambdaQueryWrapper<Customer>()
                        .eq(Customer::getPhone, phone)
                        .eq(Customer::getDeleted, 0)
        );
    }

    public PageResult<Customer> getCustomerList(PageQuery query, String keyword) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Customer> page = 
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(query.getCurrent(), query.getSize());
        
        LambdaQueryWrapper<Customer> wrapper = new LambdaQueryWrapper<Customer>()
                .eq(Customer::getDeleted, 0)
                .orderByDesc(Customer::getCreatedTime);

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w
                    .like(Customer::getRealName, keyword)
                    .or().like(Customer::getPhone, keyword)
            );
        }

        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Customer> result = 
                customerMapper.selectPage(page, wrapper);

        return new PageResult<>(
                result.getRecords(),
                result.getTotal(),
                result.getSize(),
                result.getCurrent()
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public Vehicle createVehicle(Vehicle vehicle) {
        Customer customer = customerMapper.selectById(vehicle.getCustomerId());
        if (customer == null || customer.getDeleted() == 1) {
            throw new BusinessException("客户不存在");
        }

        Vehicle existVehicle = vehicleMapper.selectOne(
                new LambdaQueryWrapper<Vehicle>()
                        .eq(Vehicle::getPlateNumber, vehicle.getPlateNumber())
                        .eq(Vehicle::getDeleted, 0)
        );
        if (existVehicle != null) {
            throw new BusinessException("车牌号已存在");
        }

        vehicle.setDeleted(0);
        vehicle.setCreatedTime(LocalDateTime.now());
        vehicle.setUpdatedTime(LocalDateTime.now());
        vehicleMapper.insert(vehicle);
        return vehicle;
    }

    public Vehicle getVehicleById(Long id) {
        Vehicle vehicle = vehicleMapper.selectById(id);
        if (vehicle == null || vehicle.getDeleted() == 1) {
            throw new BusinessException("车辆不存在");
        }
        return vehicle;
    }

    public List<Vehicle> getVehiclesByCustomerId(Long customerId) {
        return vehicleMapper.selectList(
                new LambdaQueryWrapper<Vehicle>()
                        .eq(Vehicle::getCustomerId, customerId)
                        .eq(Vehicle::getDeleted, 0)
                        .orderByDesc(Vehicle::getCreatedTime)
        );
    }
}
