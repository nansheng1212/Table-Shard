# Table Shard Tool - MyBatis 表分片工具

## 📋 项目概述

**Table Shard Tool** 是一个基于 MyBatis 拦截器机制实现的**表分片（Table Sharding）工具库**。它能够在 SQL 执行时自动将表名路由到对应的分表，实现水平分表功能，**无需修改任何业务代码**。

### 核心价值

- ✅ **零侵入**：通过 MyBatis 拦截器自动拦截 SQL，业务代码无需改动
- ✅ **灵活策略**：支持日期分表、自定义分表等多种分片策略
- ✅ **复杂 SQL 支持**：支持嵌套查询、JOIN、子查询等复杂场景
- ✅ **高性能**：SQL 解析结果缓存，避免重复解析
- ✅ **易扩展**：采用策略模式设计，轻松扩展新的分片策略

---

## 🏗️ 技术架构

### 技术栈

- **Java 8**
- **MyBatis 3.5.6** - 拦截器机制
- **Spring Boot 2.7.18** - 自动配置
- **Druid 1.1.10** - SQL 语法树解析
- **FastJSON 1.2.83** - JSON 处理

### 核心工作原理

```
SQL执行请求
    ↓
MyBatis拦截器拦截 (MybatisStatementInterceptor)
    ↓
Druid解析SQL语法树
    ↓
提取分片字段值 (从参数中解析)
    ↓
策略工厂获取对应策略 (ShardStrategyFactory)
    ↓
计算目标表名 (DateShardStrategy / CustomShardStrategy)
    ↓
正则替换SQL中的表名
    ↓
执行修改后的SQL
```

### 项目结构

```
src/main/java/com/iwhalecloud/shard/
├── annotation/              # 注解定义
│   └── CustomShard.java    # 自定义分片注解
├── config/                  # 配置类
│   ├── ShardConfig.java    # 分片配置主类
│   ├── TableShardConfig.java
│   ├── CustomTableShardConfig.java
│   └── DateConfigShardConfig.java
├── param/                   # 参数对象
│   ├── ShardParam.java
│   ├── CustomShardParam.java
│   └── DateShardParam.java
├── pojo/                    # 实体类
│   └── SQLParseContext.java # SQL解析上下文
├── strategy/                # 分片策略
│   ├── ShardStrategy.java  # 策略接口
│   ├── ShardStrategyFactory.java # 策略工厂
│   ├── ShardStrategyEnum.java
│   ├── DateShardStrategy.java
│   └── CustomShardStrategy.java
├── util/                    # 工具类
│   ├── ReflectionUtils.java
│   └── TypeUtil.java
├── MybatisStatementInterceptor.java      # MyBatis拦截器（新版本）
├── MybatisStatementInterceptorLegacy.java # MyBatis拦截器（老版本兼容）
└── TableShardStrategyAutoConfiguration.java # Spring自动配置
```

---

## 🎯 核心功能

### 1. 分片策略

#### 日期分表策略 (DATE)

根据当前日期自动路由到对应的分表，适用于按时间维度分表的场景。

**特点：**
- 自动按日期格式生成表名后缀
- 支持自定义日期格式（如：yyyyMM、yyyyMMdd）
- 适用于日志表、订单表等时间序列数据

**示例：**
- 配置表名：`user`
- 日期格式：`yyyyMMdd`
- 实际表名：`user_20240101`

#### 自定义分表策略 (CUSTOM)

根据业务字段值（如区域代码、租户ID等）路由到对应的分表。

**特点：**
- 支持从多个字段提取分片键（SEGM_ID、OLD_ID_EQP、REGION_ID）
- 支持通过 `@CustomShard` 注解直接指定分片字段
- 适用于按业务维度分表的场景

**示例：**
- 配置表名：`order`
- 分片字段：`REGION_ID`
- 分片逻辑：提取后4位作为区域代码
- 实际表名：`order_0101`（当 REGION_ID 后4位为 0101 时）

### 2. SQL 类型支持

| SQL 类型 | 支持情况 | 说明 |
|---------|---------|------|
| SELECT | ✅ 完全支持 | 支持嵌套查询、JOIN、子查询、WHERE 子查询 |
| INSERT | ✅ 完全支持 | 从 VALUES 子句提取字段值 |
| UPDATE | ✅ 完全支持 | 从 SET 子句和 WHERE 条件提取字段值 |
| DELETE | ✅ 完全支持 | 从 WHERE 条件提取字段值 |

### 3. 复杂 SQL 场景支持

- ✅ **嵌套 SQL**：支持多层嵌套的子查询
- ✅ **JOIN 查询**：支持多表关联查询，自动识别分片表别名
- ✅ **WHERE 子查询**：递归解析 WHERE 条件中的子查询
- ✅ **Oracle 语法**：支持 START WITH、CONNECT BY 等 Oracle 特有语法

### 4. 参数解析能力

- ✅ **Map 参数**：从 Map 中提取字段值
- ✅ **POJO 参数**：从对象属性中提取字段值
- ✅ **基本类型**：直接使用参数值
- ✅ **List 参数**：支持 List 类型，默认取第一条数据作为分片依据
- ✅ **List 别名**：支持自定义 List 参数别名
- ✅ **注解指定**：通过 `@CustomShard` 注解直接指定分片字段

---

## 📖 使用说明

### 1. 添加依赖

```xml
<dependency>
    <groupId>com.iwhalecloud</groupId>
    <artifactId>table-shard-tool</artifactId>
    <version>1.0</version>
</dependency>
```

### 2. 配置文件

在 `application.yml` 或 `application.properties` 中配置分片规则：

#### 日期分表配置

```yaml
sharding:
  date-config-shard-configs:
    - table-name: user              # 原始表名
      actual-data-nodes: user_$->{yyyyMM}     # 分表前缀
      strategy: DATE         # 日期格式
```

#### 自定义分表配置

```yaml
sharding:
  custom-table-shard-configs:
    - table-name: order             # 原始表名
      shard-columns: REGION_ID      # 分片字段（多个用逗号分隔）
      actual-data-nodes: order_$->{3301..3311}
      strategy: CUSTOM
```

### 3. 代码使用

#### 方式一：自动解析（推荐）

工具会自动解析 SQL 和参数，提取分片字段值：

```java
// Mapper 接口
@Mapper
public interface OrderMapper {
    // 工具会自动从参数中提取 REGION_ID 进行分表
    void insertOrder(@Param("REGION_ID") String regionId, @Param("amount") BigDecimal amount);
}
```

#### 方式二：使用注解

对于复杂 SQL，可以使用 `@CustomShard` 注解直接指定分片字段：

```java
@Mapper
public interface OrderMapper {
    // 使用注解直接指定分片字段
    void insertOrder(@CustomShard(property = "order.regionId", column = "REGION_ID") 
                     @Param("order") Order order);
}
```

---

## 🔧 配置说明

### ShardConfig 配置类

主配置类，通过 `@ConfigurationProperties` 绑定配置：

```java
@ConfigurationProperties(prefix = "sharding")
public class ShardConfig {
    private List<CustomTableShardConfig> customTableShardConfigs;
    private List<DateConfigShardConfig> dateConfigShardConfigs;
}
```

### TableShardConfig 配置项

| 配置项 | 类型 | 说明 |
|-------|------|------|
| tableName | String | 原始表名（需要分片的表） |
| strategy | ShardStrategyEnum | 分片策略类型（DATE / CUSTOM） |

### DateConfigShardConfig 配置项

| 配置项 | 类型 | 说明 |
|-------|------|------|
| shardTablePrefix | String | 分表前缀 |
| dateFormat | String | 日期格式（如：yyyyMMdd） |

### CustomTableShardConfig 配置项

| 配置项 | 类型 | 说明 |
|-------|------|------|
| shardColumns | String | 分片字段（多个用逗号分隔） |
| shardTables | List<String> | 分表列表 |

---

## 🎨 设计亮点

### 1. 策略模式 + 工厂模式

采用策略模式设计分片策略，通过工厂类统一管理，易于扩展：

```java
// 策略接口
public interface ShardStrategy {
    ShardStrategyEnum getType();
    String getShardTableName(ShardParam param);
}

// 策略工厂
@Component
public class ShardStrategyFactory {
    // 从 Spring IOC 容器自动加载所有策略实现
    public <T extends ShardStrategy> T getServiceMode(ShardStrategyEnum type);
}
```

**优势：**
- 新增分片策略只需实现 `ShardStrategy` 接口并注册为 Spring Bean
- 策略之间相互独立，互不影响
- 符合开闭原则，对扩展开放，对修改关闭

### 2. SQL 解析上下文复用

引入 `SQLParseContext` 统一管理 SQL 解析过程中的所有参数和结果：

```java
public class SQLParseContext {
    private boolean parse;                    // 是否已解析
    private List<Object> parameters;         // 参数列表
    private Map<String, String> columnValues; // 字段值映射
    private Set<String> shardTableIdentifiers; // 分片表别名
    private String listAlias;                 // List 参数别名
}
```

**优势：**
- 避免参数列表过长，代码更清晰
- 解析结果可复用，提升性能
- 统一管理解析状态，避免重复解析

### 3. 递归解析 WHERE 子查询

支持复杂嵌套查询，递归解析 WHERE 条件中的子查询：

```java
private void parseWhereColumns(SQLExpr expr, SQLParseContext context) {
    if (expr instanceof SQLQueryExpr) {
        // 递归处理子查询
        SQLSelectQueryBlock queryBlock = ((SQLQueryExpr) expr).getSubQuery().getQueryBlock();
        handleSelect(queryBlock, context);
    }
    // ... 其他表达式处理
}
```

### 4. 版本兼容性处理

- **MyBatis 版本兼容**：提供 `MybatisStatementInterceptorLegacy` 支持 MyBatis 3.4.0 以下版本
- **Spring 版本兼容**：移除 Lambda 和 Stream，兼容 Spring Context 3.x
- **Lombok 兼容**：弃用 `@RequiredArgsConstructor`，主动声明构造器注入

### 5. 性能优化

- **SQL 解析缓存**：通过 `SQLParseContext.isParse()` 标志避免重复解析
- **正则表达式优化**：使用精确的正则匹配表名，避免误替换
- **参数解析优化**：支持多种参数类型，减少反射调用

---

## 🚀 技术难点与解决方案

### 难点 1：SQL 语法树解析

**挑战：** 需要准确解析 SQL 语法树，提取字段与参数值的映射关系。

**解决方案：**
- 使用 Druid SQL 解析器，支持多种数据库方言
- 针对不同 SQL 类型（INSERT/UPDATE/DELETE/SELECT）分别处理
- 递归遍历语法树，处理嵌套查询和复杂表达式

### 难点 2：参数值提取

**挑战：** MyBatis 参数映射复杂，支持 Map、POJO、基本类型等多种形式。

**解决方案：**
- 通过 `BoundSql.getParameterMappings()` 获取参数映射
- 使用 FastJSON 将对象转换为 JSON，统一处理
- 支持 `__frch_` 前缀的循环参数（foreach 场景）
- 支持 List 类型参数，取第一条作为分片依据

### 难点 3：表名精确替换

**挑战：** 需要精确替换表名，避免误替换字段名、别名等。

**解决方案：**
- 使用正则表达式匹配单词边界：`(?i)(\\s+)tableName(\\s+)`
- 保留前后空格，确保替换的准确性
- 通过反射修改 `BoundSql.sql` 字段

### 难点 4：JOIN 查询中的表别名识别

**挑战：** JOIN 查询中需要识别分片表的别名，正确提取字段值。

**解决方案：**
- 递归解析 JOIN 语法树，收集所有分片表的别名
- 在解析字段时，通过 `SQLPropertyExpr.getOwnernName()` 判断是否属于分片表
- 只处理分片表字段，忽略其他表的字段

---

## 📝 版本历史

### 1.0.0

- ✅ 初始化分表工具
- ✅ 新增日期分表策略，使用 Druid 工具解析 SQL
- ✅ 支持单个 SQL 多个表需要替换，支持嵌套 SQL
- ✅ 支持 list 类型入参取第一条数据作为分表依据（参数名默认 list）
- ✅ 移除 lambda 及 Stream 流（SpringContext 3.x 版本不支持）
- ✅ 支持 where 条件子查询，递归解析 where 子查询条件
- ✅ 新增 SqlParseContext，简化参数列表，避免参数列表过长
- ✅ 复用 SQL 字段数据解析结果
- ✅ 修复 Update 语句 Bug，解析 SQL 时字段未使用占位符，跳过参数匹配
- ✅ MyBatis 老版本兼容，ReflectorFactory 移除
- ✅ 老版本兼容，弃用 RequiredArgsConstructor，主动声明构造器注入
- ✅ 支持 list 类型别名读取
- ✅ 新增 CustomShard 注解直接分表不解析 SQL（针对不好解析的 SQL，直接通过注解）
- ✅ 新增 MybatisStatementInterceptorLegacy 支持老版本 MyBatis（MyBatis 版本低于 3.4.0 时注入）

---

## 🔍 适用场景

### 推荐使用场景

1. **时间序列数据分表**
   - 日志表、订单表、交易记录表
   - 使用日期分表策略，按天/月分表

2. **业务维度分表**
   - 按区域、租户、业务线分表
   - 使用自定义分表策略，根据业务字段路由

3. **大数据量场景**
   - 单表数据量超过千万级别
   - 需要水平分表提升查询性能

### 不推荐使用场景

1. **跨分片查询**：工具不支持跨多个分表的聚合查询
2. **事务一致性要求极高**：分表后事务处理更复杂
3. **表结构频繁变更**：分表后表结构变更成本较高

---

## 🤝 贡献指南

欢迎提交 Issue 和 Pull Request 来