package com.iwhalecloud.testdemo;

import com.iwhalecloud.testdemo.entity.OrderDetail;
import com.iwhalecloud.testdemo.service.*;
import lombok.var;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

/**
 * 分表插件测试类
 * 
 * 测试说明：
 * 1. 日期分表测试：验证按日期自动路由到对应分表
 * 2. 自定义分表测试：验证根据业务字段自动路由到对应分表
 * 3. 注解方式测试：验证使用@CustomShard注解的分表功能
 * 
 * @author test
 */
@SpringBootTest
public class TableShardTestApplicationTests {

    @Autowired
    private UserLogService userLogService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderDetailService orderDetailService;

    @Autowired
    private EquipmentService equipmentService;

    /**
     * 测试1：日期分表 - 用户日志（按天分表）
     * 
     * 预期结果：数据会自动路由到 user_log_20240101 这样的分表
     * 可以通过查看MyBatis日志确认SQL中的表名已被替换
     */
    @Test
    public void testUserLogDateSharding() {
        System.out.println("========== 测试1：日期分表 - 用户日志 ==========");
        
        // 创建用户日志
        Long logId = userLogService.createLog(1001L, "LOGIN", "用户登录系统");
        System.out.println("创建用户日志成功，日志ID: " + logId);
        
        // 查询日志
        var log = userLogService.getLogById(logId);
        System.out.println("查询日志成功: " + log);
        
        // 更新日志
        userLogService.updateLogContent(logId, "用户登录系统 - 已更新");
        System.out.println("更新日志成功");
        
        // 查询用户日志列表
        var logs = userLogService.getUserLogs(1001L);
        System.out.println("查询用户日志列表，共 " + logs.size() + " 条");
        
        System.out.println("测试完成！请查看MyBatis日志确认表名已被替换为 user_log_YYYYMMDD 格式\n");
    }

    /**
     * 测试2：日期分表 - 订单（按月分表）
     * 
     * 预期结果：数据会自动路由到 order_202401 这样的分表
     */
    @Test
    public void testOrderDateSharding() {
        System.out.println("========== 测试2：日期分表 - 订单（按月分表） ==========");
        
        // 创建订单
        Long orderId = orderService.createOrder(2001L, new BigDecimal("999.99"));
        System.out.println("创建订单成功，订单ID: " + orderId);
        
        // 查询订单
        var order = orderService.getOrder(orderId);
        System.out.println("查询订单成功: " + order);
        
        // 更新订单状态
        orderService.updateOrderStatus(orderId, "PAID");
        System.out.println("更新订单状态成功");
        
        // 查询用户订单列表
        var orders = orderService.getUserOrders(2001L);
        System.out.println("查询用户订单列表，共 " + orders.size() + " 条");
        
        System.out.println("测试完成！请查看MyBatis日志确认表名已被替换为 order_YYYYMM 格式\n");
    }

    /**
     * 测试3：自定义分表 - 订单详情（按区域分表）
     * 
     * 预期结果：根据REGION_ID的后4位，数据会自动路由到 order_detail_0101 这样的分表
     * 例如：REGION_ID = "33010101" -> 路由到 order_detail_0101
     */
    @Test
    public void testOrderDetailCustomSharding() {
        System.out.println("========== 测试3：自定义分表 - 订单详情（按区域分表） ==========");
        
        // 测试区域ID：33010101 -> 后4位是 0101，应该路由到 order_detail_0101
        String regionId1 = "33010101";
        Long detailId1 = orderDetailService.createOrderDetail(
            3001L, regionId1, 1001L, "商品A", 2, new BigDecimal("99.99"));
        System.out.println("创建订单详情成功，详情ID: " + detailId1 + 
                         "，区域ID: " + regionId1 + 
                         "，应路由到: order_detail_0101");
        
        // 测试区域ID：33010102 -> 后4位是 0102，应该路由到 order_detail_0102
        String regionId2 = "33010102";
        Long detailId2 = orderDetailService.createOrderDetail(
            3001L, regionId2, 1002L, "商品B", 3, new BigDecimal("199.99"));
        System.out.println("创建订单详情成功，详情ID: " + detailId2 + 
                         "，区域ID: " + regionId2 + 
                         "，应路由到: order_detail_0102");
        
        // 查询订单详情
        var detail1 = orderDetailService.getOrderDetail(detailId1, regionId1);
        System.out.println("查询订单详情成功: " + detail1);
        
        // 更新订单详情
        orderDetailService.updateQuantity(detailId1, regionId1, 5);
        System.out.println("更新订单详情数量成功");
        
        // 查询订单详情列表
        var details = orderDetailService.getOrderDetails(3001L, regionId1);
        System.out.println("查询订单详情列表，共 " + details.size() + " 条");
        
        System.out.println("测试完成！请查看MyBatis日志确认表名已被替换为 order_detail_XXXX 格式\n");
    }

    /**
     * 测试4：自定义分表 - 使用注解方式
     * 
     * 预期结果：使用@CustomShard注解直接指定分片字段，无需解析SQL
     */
    @Test
    public void testOrderDetailWithAnnotation() {
        System.out.println("========== 测试4：自定义分表 - 使用注解方式 ==========");
        
        OrderDetail detail = new OrderDetail();
        detail.setOrderId(4001L);
        detail.setRegionId("33010103");  // 后4位是 0103
        detail.setProductId(1003L);
        detail.setProductName("商品C");
        detail.setQuantity(1);
        detail.setPrice(new BigDecimal("299.99"));
        detail.setSubtotal(new BigDecimal("299.99"));
        
        Long detailId = orderDetailService.createOrderDetailWithAnnotation(detail);
        System.out.println("使用注解方式创建订单详情成功，详情ID: " + detailId);
        System.out.println("应路由到: order_detail_0103");
        
        System.out.println("测试完成！请查看MyBatis日志确认表名已被替换\n");
    }

    /**
     * 测试5：自定义分表 - 设备（支持多个分片字段）
     * 
     * 预期结果：根据SEGM_ID、OLD_ID_EQP或REGION_ID自动路由
     * 优先级：SEGM_ID > OLD_ID_EQP > REGION_ID
     */
    @Test
    public void testEquipmentCustomSharding() {
        System.out.println("========== 测试5：自定义分表 - 设备（多分片字段） ==========");
        
        // 测试1：使用SEGM_ID分片（优先级最高）
        // SEGM_ID = "1234567890" -> 提取第5-9位 "5678"，但实际是提取后4位，应该是 "7890"
        // 根据代码逻辑，SEGM_ID是提取第5-9位（索引5-9），即substring(5, 9)
        String segmId = "1234567890";  // 提取 5678
        Long equipmentId1 = equipmentService.createEquipment(
            "设备A", segmId, null, null, "ACTIVE");
        System.out.println("创建设备成功（使用SEGM_ID），设备ID: " + equipmentId1 + 
                         "，SEGM_ID: " + segmId);
        
        // 测试2：使用OLD_ID_EQP分片
        // OLD_ID_EQP = "33010001" -> 提取前4位 "3301"，应该路由到 equipment_3301
        String oldIdEqp = "33010001";
        Long equipmentId2 = equipmentService.createEquipment(
            "设备B", null, oldIdEqp, null, "ACTIVE");
        System.out.println("创建设备成功（使用OLD_ID_EQP），设备ID: " + equipmentId2 + 
                         "，OLD_ID_EQP: " + oldIdEqp + 
                         "，应路由到: equipment_3301");
        
        // 测试3：使用REGION_ID分片
        // REGION_ID = "3302" -> 提取后4位 "3302"，应该路由到 equipment_3302
        String regionId = "3302";
        Long equipmentId3 = equipmentService.createEquipment(
            "设备C", null, null, regionId, "ACTIVE");
        System.out.println("创建设备成功（使用REGION_ID），设备ID: " + equipmentId3 + 
                         "，REGION_ID: " + regionId + 
                         "，应路由到: equipment_3302");
        
        // 查询设备
        var equipment = equipmentService.getEquipment(equipmentId2, null);
        System.out.println("查询设备成功: " + equipment);
        
        // 更新设备状态
        equipmentService.updateEquipmentStatus(equipmentId3, regionId, "INACTIVE");
        System.out.println("更新设备状态成功");
        
        // 查询区域设备列表
        var equipments = equipmentService.getEquipmentByRegion(regionId);
        System.out.println("查询区域设备列表，共 " + equipments.size() + " 条");
        
        System.out.println("测试完成！请查看MyBatis日志确认表名已被替换\n");
    }

    /**
     * 综合测试：测试所有分表功能
     */
    @Test
    public void testAllSharding() {
        System.out.println("========== 综合测试：所有分表功能 ==========\n");
        
        testUserLogDateSharding();
        testOrderDateSharding();
        testOrderDetailCustomSharding();
        testOrderDetailWithAnnotation();
        testEquipmentCustomSharding();
        
        System.out.println("========== 所有测试完成！ ==========");
        System.out.println("请查看MyBatis日志，确认所有SQL中的表名都已被正确替换为分表名");
    }
}

