package com.dealership.service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dealership.service.entity.WorkOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface WorkOrderMapper extends BaseMapper<WorkOrder> {

    @Select("SELECT DATE_FORMAT(completed_time, '%Y-%m') AS month, " +
            "COALESCE(SUM(actual_amount), 0) AS total_amount, " +
            "COALESCE(SUM(material_cost), 0) AS material_cost, " +
            "COALESCE(SUM(labor_cost), 0) AS labor_cost, " +
            "COUNT(*) AS order_count " +
            "FROM work_order " +
            "WHERE status = 'COMPLETED' " +
            "AND completed_time BETWEEN #{startTime} AND #{endTime} " +
            "AND deleted = 0 " +
            "GROUP BY month " +
            "ORDER BY month")
    List<Map<String, Object>> selectMonthlyRevenue(
            @Param("startTime") String startTime,
            @Param("endTime") String endTime);

    @Select("SELECT technician_id, COUNT(*) AS order_count " +
            "FROM work_order " +
            "WHERE status = 'COMPLETED' " +
            "AND completed_time BETWEEN #{startTime} AND #{endTime} " +
            "AND technician_id IS NOT NULL " +
            "AND deleted = 0 " +
            "GROUP BY technician_id " +
            "ORDER BY order_count DESC")
    List<Map<String, Object>> selectTechnicianOrderCount(
            @Param("startTime") String startTime,
            @Param("endTime") String endTime);
}
