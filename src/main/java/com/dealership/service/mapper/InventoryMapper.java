package com.dealership.service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dealership.service.entity.Inventory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface InventoryMapper extends BaseMapper<Inventory> {

    @Select("SELECT * FROM inventory WHERE part_id = #{partId} AND warehouse_id = #{warehouseId} FOR UPDATE")
    Inventory selectByPartIdForUpdate(@Param("partId") Long partId, @Param("warehouseId") Long warehouseId);

    @Update("UPDATE inventory SET " +
            "quantity = quantity + #{changeQuantity}, " +
            "available_quantity = available_quantity + #{changeQuantity}, " +
            "updated_time = NOW() " +
            "WHERE id = #{id}")
    int updateQuantity(@Param("id") Long id, @Param("changeQuantity") Integer changeQuantity);

    @Select("SELECT i.*, p.part_code, p.part_name, p.category, p.brand, p.specification, p.unit, " +
            "p.retail_price, p.cost_price, p.min_stock " +
            "FROM inventory i " +
            "INNER JOIN part p ON i.part_id = p.id " +
            "WHERE i.available_quantity <= p.min_stock " +
            "AND i.deleted = 0 AND p.deleted = 0")
    List<Inventory> selectLowInventoryParts();
}
