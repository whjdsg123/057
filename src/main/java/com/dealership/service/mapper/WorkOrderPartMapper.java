package com.dealership.service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dealership.service.entity.WorkOrderPart;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface WorkOrderPartMapper extends BaseMapper<WorkOrderPart> {

    @Select("SELECT p.id AS part_id, p.part_code, p.part_name, " +
            "SUM(wop.quantity) AS total_quantity " +
            "FROM work_order_part wop " +
            "INNER JOIN part p ON wop.part_id = p.id " +
            "INNER JOIN work_order wo ON wop.order_id = wo.id " +
            "WHERE wo.status = 'COMPLETED' " +
            "AND wo.completed_time BETWEEN #{startTime} AND #{endTime} " +
            "AND wop.deleted = 0 " +
            "AND p.deleted = 0 " +
            "GROUP BY p.id, p.part_code, p.part_name " +
            "ORDER BY total_quantity DESC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> selectTopUsedParts(
            @Param("startTime") String startTime,
            @Param("endTime") String endTime,
            @Param("limit") Integer limit);
}
