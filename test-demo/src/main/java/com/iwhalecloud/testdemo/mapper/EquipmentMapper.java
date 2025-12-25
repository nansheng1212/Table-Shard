package com.iwhalecloud.testdemo.mapper;

import com.iwhalecloud.testdemo.entity.Equipment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 设备Mapper - 测试自定义分表（支持多个分片字段）
 * 
 * @author test
 */
@Mapper
public interface EquipmentMapper {
    
    /**
     * 插入设备 - 自动根据SEGM_ID、OLD_ID_EQP或REGION_ID路由
     * 
     * @param equipment 设备对象
     * @return 影响行数
     */
    int insert(Equipment equipment);
    
    /**
     * 根据设备ID查询
     * 
     * @param equipmentId 设备ID
     * @param segmId 分段ID（分片字段，用于路由）
     * @return 设备对象
     */
    Equipment selectById(@Param("equipmentId") Long equipmentId, 
                        @Param("SEGM_ID") String segmId);
    
    /**
     * 根据区域ID查询设备列表
     * 
     * @param regionId 区域ID（分片字段）
     * @return 设备列表
     */
    List<Equipment> selectByRegionId(@Param("REGION_ID") String regionId);
    
    /**
     * 更新设备状态
     * 
     * @param equipmentId 设备ID
     * @param regionId 区域ID（分片字段）
     * @param status 新状态
     * @return 影响行数
     */
    int updateStatus(@Param("equipmentId") Long equipmentId, 
                    @Param("REGION_ID") String regionId, 
                    @Param("status") String status);
}

