# Table Shard Tool 测试项目

这是一个用于测试 `table-shard-tool` 分表插件的完整示例项目。

## 📋 项目说明

本项目演示了如何使用分表插件实现：
- ✅ **日期分表**：按天/月自动分表（用户日志、订单）
- ✅ **自定义分表**：按业务字段自动分表（订单详情、设备）
- ✅ **注解方式**：使用 `@CustomShard` 注解指定分片字段
- ✅ **多分片字段**：支持多个分片字段的优先级匹配

## 🚀 快速开始

### 1. 环境要求

- JDK 8+
- Maven 3.6+
- Oracle 数据库（或其他支持的数据库）
- 已安装并配置 `table-shard-tool` 插件

### 2. 配置数据库

修改 `src/main/resources/application.yml` 中的数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:oracle:thin:@localhost:1521:ORCL
    username: your_username
    password: your_password
```

### 3. 初始化数据库

执行 `src/main/resources/db/init.sql` 脚本创建测试表和分表：

```sql
-- 创建序列
CREATE SEQUENCE SEQ_USER_LOG START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE SEQ_ORDER START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE SEQ_ORDER_DETAIL START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE SEQ_EQUIPMENT START WITH 1 INCREMENT BY 1;

-- 创建分表（详见 init.sql）
```

**重要提示：**
- 日期分表会根据当前日期自动创建，但建议先创建几个示例分表用于测试
- 自定义分表需要根据配置创建对应的分表（如 `order_detail_0101` 到 `order_detail_0110`）

### 4. 配置分表规则

在 `application.yml` 中已配置好分表规则，可根据需要修改：

```yaml
sharding:
  # 日期分表配置
  date-config-shard-configs:
    - table-name: user_log
      actual-data-nodes: user_log_$->{yyyyMMdd}
      strategy: DATE
    - table-name: order
      actual-data-nodes: order_$->{yyyyMM}
      strategy: DATE

  # 自定义分表配置
  custom-table-shard-configs:
    - table-name: order_detail
      shard-columns: REGION_ID
      actual-data-nodes: order_detail_$->{0101..0110}
      strategy: CUSTOM
    - table-name: equipment
      shard-columns: SEGM_ID,OLD_ID_EQP,REGION_ID
      actual-data-nodes: equipment_$->{3301..3311}
      strategy: CUSTOM
```