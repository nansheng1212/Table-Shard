package com.iwhalecloud.testdemo.entity;

import lombok.Data;

/**
 * 设备实体类 - 用于测试自定义分表（支持多个分片字段）
 * 
 * @author test
 */
@Data
public class Equipment {
    /**
     * 设备ID
     */
    private Long equipmentId;
    
    /**
     * 设备名称
     */
    private String equipmentName;
    
    /**
     * 分段ID（分片字段1）
     */
    private String segmId;
    
    /**
     * 旧设备ID（分片字段2）
     */
    private String oldIdEqp;
    
    /**
     * 区域ID（分片字段3）
     */
    private String regionId;
    
    /**
     * 设备状态
     */
    private String status;
}

