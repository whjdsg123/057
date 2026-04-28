package com.dealership.service.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dealership.service.common.BusinessException;
import com.dealership.service.dto.MonthlyRevenueVO;
import com.dealership.service.dto.TechnicianRankVO;
import com.dealership.service.dto.TopPartVO;
import com.dealership.service.entity.SysUser;
import com.dealership.service.mapper.ReviewMapper;
import com.dealership.service.mapper.SysUserMapper;
import com.dealership.service.mapper.WorkOrderMapper;
import com.dealership.service.mapper.WorkOrderPartMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {

    private final WorkOrderMapper workOrderMapper;
    private final WorkOrderPartMapper workOrderPartMapper;
    private final ReviewMapper reviewMapper;
    private final SysUserMapper sysUserMapper;

    public List<MonthlyRevenueVO> getMonthlyRevenue(Integer year) {
        if (year == null) {
            year = LocalDate.now().getYear();
        }
        
        String startTime = year + "-01-01 00:00:00";
        String endTime = year + "-12-31 23:59:59";

        List<Map<String, Object>> results = workOrderMapper.selectMonthlyRevenue(startTime, endTime);

        List<MonthlyRevenueVO> voList = new ArrayList<>();
        for (Map<String, Object> result : results) {
            MonthlyRevenueVO vo = new MonthlyRevenueVO();
            vo.setMonth((String) result.get("month"));
            vo.setTotalAmount((BigDecimal) result.get("total_amount"));
            vo.setMaterialCost((BigDecimal) result.get("material_cost"));
            vo.setLaborCost((BigDecimal) result.get("labor_cost"));
            vo.setOrderCount(((Long) result.get("order_count")).intValue());
            voList.add(vo);
        }

        return voList;
    }

    public List<TopPartVO> getTopUsedParts(Integer year, Integer month, Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        if (year == null) {
            year = LocalDate.now().getYear();
        }

        String startTime, endTime;
        if (month != null && month >= 1 && month <= 12) {
            startTime = String.format("%d-%02d-01 00:00:00", year, month);
            if (month == 12) {
                endTime = String.format("%d-12-31 23:59:59", year);
            } else {
                endTime = String.format("%d-%02d-01 00:00:00", year, month + 1);
            }
        } else {
            startTime = year + "-01-01 00:00:00";
            endTime = year + "-12-31 23:59:59";
        }

        List<Map<String, Object>> results = workOrderPartMapper.selectTopUsedParts(startTime, endTime, limit);

        List<TopPartVO> voList = new ArrayList<>();
        for (Map<String, Object> result : results) {
            TopPartVO vo = new TopPartVO();
            vo.setPartId((Long) result.get("part_id"));
            vo.setPartCode((String) result.get("part_code"));
            vo.setPartName((String) result.get("part_name"));
            vo.setTotalQuantity(((Long) result.get("total_quantity")).intValue());
            voList.add(vo);
        }

        return voList;
    }

    public List<TechnicianRankVO> getTechnicianRank(Integer year, Integer month) {
        if (year == null) {
            year = LocalDate.now().getYear();
        }

        String startTime, endTime;
        if (month != null && month >= 1 && month <= 12) {
            startTime = String.format("%d-%02d-01 00:00:00", year, month);
            if (month == 12) {
                endTime = String.format("%d-12-31 23:59:59", year);
            } else {
                endTime = String.format("%d-%02d-01 00:00:00", year, month + 1);
            }
        } else {
            startTime = year + "-01-01 00:00:00";
            endTime = year + "-12-31 23:59:59";
        }

        List<Map<String, Object>> orderCountResults = workOrderMapper.selectTechnicianOrderCount(startTime, endTime);
        List<Map<String, Object>> ratingResults = reviewMapper.selectTechnicianAvgRating(startTime, endTime);

        Map<Long, Double> ratingMap = ratingResults.stream()
                .collect(Collectors.toMap(
                        m -> (Long) m.get("technician_id"),
                        m -> ((BigDecimal) m.get("avg_rating")).doubleValue()
                ));

        List<TechnicianRankVO> voList = new ArrayList<>();
        for (Map<String, Object> result : orderCountResults) {
            TechnicianRankVO vo = new TechnicianRankVO();
            Long technicianId = (Long) result.get("technician_id");
            vo.setTechnicianId(technicianId);
            vo.setOrderCount(((Long) result.get("order_count")).intValue());
            vo.setAvgRating(ratingMap.getOrDefault(technicianId, 0.0));

            SysUser technician = sysUserMapper.selectById(technicianId);
            if (technician != null) {
                vo.setTechnicianName(technician.getRealName());
            }

            voList.add(vo);
        }

        return voList;
    }
}
