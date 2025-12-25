package com.iwhalecloud.testdemo.service;

import com.iwhalecloud.testdemo.entity.Equipment;
import com.iwhalecloud.testdemo.mapper.EquipmentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 设备服务 - 测试自定义分表（支持多个分片字段）
 * 
 * @author test
 */
@Service
public class EquipmentService {

    @Autowired
    private EquipmentMapper equipmentMapper;

    /**
     * 创建设备
     * 
     * @param equipmentName 设备名称
     * @param segmId 分段ID（分片字段1）
     * @param oldIdEqp 旧设备ID（分片字段2）
     * @param regionId 区域ID（分片字段3）
     * @param status 状态
     * @return 设备ID
     */
    public Long createEquipment(String equipmentName, String segmId, 
                                String oldIdEqp, String regionId, String status) {
        Equipment equipment = new Equipment();
        equipment.setEquipmentName(equipmentName);
        equipment.setSegmId(segmId);
        equipment.setOldIdEqp(oldIdEqp);
        equipment.setRegionId(regionId);
        equipment.setStatus(status);
        
        equipmentMapper.insert(equipment);
        return equipment.getEquipmentId();
    }

    /**
     * 查询设备
     * 
     * @param equipmentId 设备ID
     * @param segmId 分段ID（分片字段，用于路由）
     * @return 设备对象
     */
    public Equipment getEquipment(Long equipmentId, String segmId) {
        return equipmentMapper.selectById(equipmentId, segmId);
    }

    /**
     * 根据区域ID查询设备列表
     * 
     * @param regionId 区域ID（分片字段）
     * @return 设备列表
     */
    public List<Equipment> getEquipmentByRegion(String regionId) {
        return equipmentMapper.selectByRegionId(regionId);
    }

    /**
     * 更新设备状态
     * 
     * @param equipmentId 设备ID
     * @param regionId 区域ID（分片字段）
     * @param status 新状态
     */
    public void updateEquipmentStatus(Long equipmentId, String regionId, String status) {
        equipmentMapper.updateStatus(equipmentId, regionId, status);
    }
}

