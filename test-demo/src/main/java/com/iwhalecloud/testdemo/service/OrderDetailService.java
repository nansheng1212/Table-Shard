package com.iwhalecloud.testdemo.service;

import com.iwhalecloud.testdemo.entity.OrderDetail;
import com.iwhalecloud.testdemo.mapper.OrderDetailMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单详情服务 - 测试自定义分表（按区域分表）
 * 
 * @author test
 */
@Service
public class OrderDetailService {

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    /**
     * 创建订单详情
     * 
     * @param orderId 订单ID
     * @param regionId 区域ID（分片字段）
     * @param productId 商品ID
     * @param productName 商品名称
     * @param quantity 数量
     * @param price 单价
     * @return 详情ID
     */
    public Long createOrderDetail(Long orderId, String regionId, Long productId, 
                                 String productName, Integer quantity, BigDecimal price) {
        OrderDetail detail = new OrderDetail();
        detail.setOrderId(orderId);
        detail.setRegionId(regionId);
        detail.setProductId(productId);
        detail.setProductName(productName);
        detail.setQuantity(quantity);
        detail.setPrice(price);
        detail.setSubtotal(price.multiply(new BigDecimal(quantity)));
        
        orderDetailMapper.insert(detail);
        return detail.getDetailId();
    }

    /**
     * 使用注解方式创建订单详情
     * 
     * @param detail 订单详情对象
     * @return 详情ID
     */
    public Long createOrderDetailWithAnnotation(OrderDetail detail) {
        orderDetailMapper.insertWithAnnotation(detail);
        return detail.getDetailId();
    }

    /**
     * 查询订单详情列表
     * 
     * @param orderId 订单ID
     * @param regionId 区域ID（分片字段）
     * @return 详情列表
     */
    public List<OrderDetail> getOrderDetails(Long orderId, String regionId) {
        return orderDetailMapper.selectByOrderId(orderId, regionId);
    }

    /**
     * 查询订单详情
     * 
     * @param detailId 详情ID
     * @param regionId 区域ID（分片字段）
     * @return 详情对象
     */
    public OrderDetail getOrderDetail(Long detailId, String regionId) {
        return orderDetailMapper.selectById(detailId, regionId);
    }

    /**
     * 更新订单详情数量
     * 
     * @param detailId 详情ID
     * @param regionId 区域ID（分片字段）
     * @param quantity 新数量
     */
    public void updateQuantity(Long detailId, String regionId, Integer quantity) {
        orderDetailMapper.updateQuantity(detailId, regionId, quantity);
    }

    /**
     * 删除订单详情
     * 
     * @param detailId 详情ID
     * @param regionId 区域ID（分片字段）
     */
    public void deleteOrderDetail(Long detailId, String regionId) {
        orderDetailMapper.deleteById(detailId, regionId);
    }
}

