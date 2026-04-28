package com.dealership.service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dealership.service.entity.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ReviewMapper extends BaseMapper<Review> {

    @Select("SELECT technician_id, AVG(rating) AS avg_rating " +
            "FROM review " +
            "WHERE technician_id IS NOT NULL " +
            "AND created_time BETWEEN #{startTime} AND #{endTime} " +
            "AND deleted = 0 " +
            "GROUP BY technician_id")
    List<Map<String, Object>> selectTechnicianAvgRating(
            @Param("startTime") String startTime,
            @Param("endTime") String endTime);
}
