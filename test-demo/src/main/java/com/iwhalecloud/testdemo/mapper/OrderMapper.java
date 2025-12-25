package com.iwhalecloud.testdemo.mapper;

import com.iwhalecloud.testdemo.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单Mapper - 测试日期分表（按月分表）
 * 
 * @author test
 */
@Mapper
public interface OrderMapper {
    
    /**
     * 插入订单 - 自动路由到对应月份的分表
     * 
     * @param order 订单对象
     * @return 影响行数
     */
    int insert(Order order);
    
    /**
     * 根据订单ID查询
     * 
     * @param orderId 订单ID
     * @return 订单对象
     */
    Order selectByOrderId(@Param("orderId") Long orderId);
    
    /**
     * 根据用户ID查询订单列表
     * 
     * @param userId 用户ID
     * @return 订单列表
     */
    List<Order> selectByUserId(@Param("userId") Long userId);
    
    /**
     * 更新订单状态
     * 
     * @param orderId 订单ID
     * @param status 新状态
     * @return 影响行数
     */
    int updateStatus(@Param("orderId") Long orderId, @Param("status") String status);
}

