package com.iwhalecloud.testdemo.mapper;

import com.iwhalecloud.testdemo.entity.OrderDetail;
import com.iwhalecloud.shard.annotation.CustomShard;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单详情Mapper - 测试自定义分表（按区域分表）
 * 
 * @author test
 */
@Mapper
public interface OrderDetailMapper {
    
    /**
     * 插入订单详情 - 自动根据REGION_ID路由到对应分表
     * 
     * @param orderDetail 订单详情对象
     * @return 影响行数
     */
    int insert(OrderDetail orderDetail);
    
    /**
     * 使用注解方式插入 - 直接指定分片字段
     * 
     * @param orderDetail 订单详情对象
     * @return 影响行数
     */
    int insertWithAnnotation(@CustomShard(property = "orderDetail.regionId", column = "REGION_ID") 
                             @Param("orderDetail") OrderDetail orderDetail);
    
    /**
     * 根据订单ID查询详情列表
     * 
     * @param orderId 订单ID
     * @param regionId 区域ID（分片字段，用于路由）
     * @return 详情列表
     */
    List<OrderDetail> selectByOrderId(@Param("orderId") Long orderId, 
                                      @Param("REGION_ID") String regionId);
    
    /**
     * 根据详情ID查询
     * 
     * @param detailId 详情ID
     * @param regionId 区域ID（分片字段）
     * @return 详情对象
     */
    OrderDetail selectById(@Param("detailId") Long detailId, 
                          @Param("REGION_ID") String regionId);
    
    /**
     * 更新订单详情
     * 
     * @param detailId 详情ID
     * @param regionId 区域ID（分片字段）
     * @param quantity 新数量
     * @return 影响行数
     */
    int updateQuantity(@Param("detailId") Long detailId, 
                      @Param("REGION_ID") String regionId, 
                      @Param("quantity") Integer quantity);
    
    /**
     * 删除订单详情
     * 
     * @param detailId 详情ID
     * @param regionId 区域ID（分片字段）
     * @return 影响行数
     */
    int deleteById(@Param("detailId") Long detailId, 
                  @Param("REGION_ID") String regionId);
}

