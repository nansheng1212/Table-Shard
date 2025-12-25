package com.iwhalecloud.testdemo.service;

import com.iwhalecloud.testdemo.entity.Order;
import com.iwhalecloud.testdemo.mapper.OrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 订单服务 - 测试日期分表（按月分表）
 * 
 * @author test
 */
@Service
public class OrderService {

    @Autowired
    private OrderMapper orderMapper;

    /**
     * 创建订单
     * 
     * @param userId 用户ID
     * @param amount 订单金额
     * @return 订单ID
     */
    public Long createOrder(Long userId, BigDecimal amount) {
        Order order = new Order();
        order.setUserId(userId);
        order.setAmount(amount);
        order.setStatus("PENDING");
        order.setCreateTime(new Date());
        
        orderMapper.insert(order);
        return order.getOrderId();
    }

    /**
     * 查询订单
     * 
     * @param orderId 订单ID
     * @return 订单对象
     */
    public Order getOrder(Long orderId) {
        return orderMapper.selectByOrderId(orderId);
    }

    /**
     * 查询用户订单列表
     * 
     * @param userId 用户ID
     * @return 订单列表
     */
    public List<Order> getUserOrders(Long userId) {
        return orderMapper.selectByUserId(userId);
    }

    /**
     * 更新订单状态
     * 
     * @param orderId 订单ID
     * @param status 新状态
     */
    public void updateOrderStatus(Long orderId, String status) {
        orderMapper.updateStatus(orderId, status);
    }
}

