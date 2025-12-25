package com.iwhalecloud.testdemo.entity;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 订单详情实体类 - 用于测试自定义分表（按区域分表）
 * 
 * @author test
 */
@Data
public class OrderDetail {
    /**
     * 订单详情ID
     */
    private Long detailId;
    
    /**
     * 订单ID
     */
    private Long orderId;
    
    /**
     * 区域ID（分片字段）
     */
    private String regionId;
    
    /**
     * 商品ID
     */
    private Long productId;
    
    /**
     * 商品名称
     */
    private String productName;
    
    /**
     * 商品数量
     */
    private Integer quantity;
    
    /**
     * 商品单价
     */
    private BigDecimal price;
    
    /**
     * 小计金额
     */
    private BigDecimal subtotal;
}

