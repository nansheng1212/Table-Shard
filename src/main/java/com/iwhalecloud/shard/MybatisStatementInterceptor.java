package com.iwhalecloud.shard;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.expr.*;
import com.alibaba.druid.sql.ast.statement.SQLDeleteStatement;
import com.alibaba.druid.sql.ast.statement.SQLInsertStatement;
import com.alibaba.druid.sql.ast.statement.SQLSelectItem;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.ast.statement.SQLSelectStatement;
import com.alibaba.druid.sql.ast.statement.SQLTableSource;
import com.alibaba.druid.sql.ast.statement.SQLUpdateSetItem;
import com.alibaba.druid.sql.ast.statement.SQLUpdateStatement;
import com.alibaba.druid.sql.dialect.oracle.ast.stmt.OracleSelectJoin;
import com.alibaba.druid.sql.dialect.oracle.ast.stmt.OracleSelectSubqueryTableSource;
import com.alibaba.druid.sql.dialect.oracle.ast.stmt.OracleSelectTableReference;
import com.alibaba.druid.sql.parser.SQLParserUtils;
import com.alibaba.druid.sql.parser.SQLStatementParser;
import com.alibaba.druid.util.JdbcUtils;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.iwhalecloud.shard.config.CustomTableShardConfig;
import com.iwhalecloud.shard.config.DateConfigShardConfig;
import com.iwhalecloud.shard.config.ShardConfig;
import com.iwhalecloud.shard.config.TableShardConfig;
import com.iwhalecloud.shard.param.CustomShardParam;
import com.iwhalecloud.shard.param.ShardParam;
import com.iwhalecloud.shard.pojo.SQLParseContext;
import com.iwhalecloud.shard.strategy.ShardStrategy;
import com.iwhalecloud.shard.strategy.ShardStrategyEnum;
import com.iwhalecloud.shard.strategy.ShardStrategyFactory;
import com.iwhalecloud.shard.util.TypeUtil;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.ParameterMapping;
import org.apache.ibatis.plugin.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.lang.reflect.Field;
import java.sql.Connection;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Intercepts({
@Signature(
type = StatementHandler.class,
method = "prepare",
args = {Connection.class, Integer.class}
)
})
@Component
public class MybatisStatementInterceptor implements Interceptor {
  private final ShardConfig shardConfig;
  private final ShardStrategyFactory strategyFactory;
  private static Map<String, TableShardConfig> shardTables;
  private static final Set<String> customTableSet = new HashSet<>();

  @PostConstruct
  public void init() {
    shardTables=shardConfig.getShardTables();
    for (CustomTableShardConfig config : shardConfig.getCustomTableShardConfigs()) {
      customTableSet.add(config.getTableName().toUpperCase());
    }
  }

  @Autowired
  public MybatisStatementInterceptor(ShardConfig shardConfig, ShardStrategyFactory strategyFactory) {
    this.shardConfig = shardConfig;
    this.strategyFactory = strategyFactory;
  }

  @Override
  public Object intercept(Invocation invocation) throws Throwable {
    SQLParseContext context = new SQLParseContext();
    StatementHandler statementHandler = (StatementHandler) invocation.getTarget();
    BoundSql boundSql = statementHandler.getBoundSql();
    for (String shardTable : shardTables.keySet()) {
      TableShardConfig tableShardConfig = shardTables.get(shardTable);
      Pattern tableNamePattern = tableShardConfig.getTableNamePattern();
      Matcher matcher = tableNamePattern.matcher(boundSql.getSql());
      if (matcher.find()) {
        ShardParam shardParam;
        if (ShardStrategyEnum.CUSTOM.equals(tableShardConfig.getStrategy())) {
          CustomTableShardConfig customTableShardConfig = (CustomTableShardConfig) tableShardConfig;
          //解析listAlias和CustomShard注解
          context.loadCustomContext(statementHandler);

          // 解析字段与值的映射
          parseSqlAndParameters(boundSql,context);
          Map<String, String> filterColumnValues = filterColumnValues(context, customTableShardConfig.getShardColumns());

          //设置自定义分表参数
          CustomShardParam customShardParam = new CustomShardParam();
          customShardParam.setShardTables(customTableShardConfig.getShardTables());
          customShardParam.setShardColumnValue(filterColumnValues);
          shardParam = customShardParam;
        }
        else if(ShardStrategyEnum.DATE.equals(tableShardConfig.getStrategy())) {
          //设置日期分表参数
          DateConfigShardConfig dateConfigShardConfig = (DateConfigShardConfig) tableShardConfig;
          shardParam = dateConfigShardConfig.getDateShardParam();
        }else {
          return invocation.proceed();
        }
        ShardStrategy serviceMode = strategyFactory.getServiceMode(tableShardConfig.getStrategy());
        String targetTableName = serviceMode.getShardTableName(shardParam);
        String originalSql = boundSql.getSql();
        originalSql = originalSql.trim();
        // 使用正则表达式匹配单词前后有空格，并忽略大小写
        String regex = "(?i)(\\s+)" + tableShardConfig.getTableName() + "(\\s+)";
        String newSql = originalSql.replaceAll(regex, "$1" + targetTableName + "$2");
        replaceSql(boundSql,newSql);
      }
    }
    return invocation.proceed();
  }

  private Map<String, String> filterColumnValues(SQLParseContext context, String shardColumns) {
    Map<String, String> columnValues = context.getColumnValues();
    String[] parts = shardColumns.split(",");
    List<String> collect = new ArrayList<>();
    for (String part : parts) {
      collect.add(part.toUpperCase());
    }
    Map<String, String> result = new HashMap<>();
    for (Map.Entry<String, String> entry : columnValues.entrySet()) {
      String upperKey = entry.getKey().toUpperCase();
      if (collect.contains(upperKey)) {
        result.put(upperKey, entry.getValue());
      }
    }
    return result;
  }

  private void parseSqlAndParameters(BoundSql boundSql,SQLParseContext context) {
    if(context.isParse()){
      return;
    }
    String rawSql = boundSql.getSql();
    // 使用 Druid 解析 SQL
    SQLStatementParser parser = SQLParserUtils.createSQLStatementParser(rawSql, JdbcUtils.ORACLE);
    SQLStatement stmt = parser.parseStatement();
    // 获取参数值数组（按占位符顺序）
    List<Object> parameters = getParameterValues(boundSql, context);
    context.setParameters(parameters);


    if (stmt instanceof SQLInsertStatement) {
      handleInsert((SQLInsertStatement) stmt, context);
    }
    else if (stmt instanceof SQLUpdateStatement) {
      handleUpdate((SQLUpdateStatement) stmt, context);
    }
    else if (stmt instanceof SQLDeleteStatement) {
      handleDelete((SQLDeleteStatement) stmt, context);
    }
    else if (stmt instanceof SQLSelectStatement) {
      SQLSelectQueryBlock queryBlock = ((SQLSelectStatement) stmt).getSelect().getQueryBlock();
      handleSelect(queryBlock, context);
    }
    context.setParse(true);
  }

  // 处理 INSERT 语句
  private void handleInsert(SQLInsertStatement insertStmt, SQLParseContext context) {
    List<Object> parameters = context.getParameters();
    Map<String, String> columnValues = context.getColumnValues();
    List<SQLExpr> columns = insertStmt.getColumns();  // 插入的字段
    SQLInsertStatement.ValuesClause valuesClause = insertStmt.getValues();  // 值列表
    List<SQLExpr> values = valuesClause.getValues();  // 值表达式（如 ?）


    int paramIndex = 0; // 用参数索引替代 offset
    // 绑定字段与参数值（假设参数顺序与插入字段顺序一致）
    for (int i = 0; i < columns.size(); i++) {
      if (values.get(i).toString().contains("?")) {
        String column = columns.get(i).toString();
        Object value = parameters.get(paramIndex++);
        columnValues.put(column, String.valueOf(value));
      }
    }
  }

  // 处理 UPDATE 语句
  private void handleUpdate(SQLUpdateStatement updateStmt, SQLParseContext context) {
    List<Object> parameters = context.getParameters();
    Map<String, String> columnValues = context.getColumnValues();
    List<SQLUpdateSetItem> items = updateStmt.getItems();  // SET 字段

    // 绑定 SET 字段与参数
    for (SQLUpdateSetItem item : items) {
      String column = item.getColumn().toString();
      if(item.getValue().toString().contains("?")){
        Object value = parameters.get(context.getAndIncrementParamIndex());
        columnValues.put(column, String.valueOf(value));
      }
    }

    // 解析 WHERE 条件中的参数（需递归遍历条件表达式）
    SQLExpr where = updateStmt.getWhere();  // WHERE 条件
    parseWhereColumns(where, context);
  }

  // 处理 DELETE 语句
  private void handleDelete(SQLDeleteStatement deleteStmt, SQLParseContext context) {
    // 绑定 WHERE 条件参数
    SQLExpr where = deleteStmt.getWhere();
    parseWhereColumns(where, context);
  }

  // 处理 SELECT 语句
  private void handleSelect(SQLSelectQueryBlock queryBlock, SQLParseContext context) {
    int placeholderNum = 0;
    for (SQLSelectItem item : queryBlock.getSelectList()) {
      placeholderNum += countPlaceholderNum(item);
    }
    context.addParamIndex(placeholderNum);

    SQLTableSource from = queryBlock.getFrom();
    Set<String> shardTableIdentifiers = new HashSet<>();
    if(from instanceof OracleSelectSubqueryTableSource){
      SQLSelectQueryBlock queryBlockInner = ((OracleSelectSubqueryTableSource) from).getSelect().getQueryBlock();
      handleSelect(queryBlockInner,context);
    }else if(from instanceof OracleSelectJoin){
      parseShardTableJoinIdentifier((OracleSelectJoin) from,shardTableIdentifiers);
      context.setShardTableIdentifiers(shardTableIdentifiers);
    }

    // 绑定 WHERE 条件参数
    SQLExpr where = queryBlock.getWhere();
    parseWhereColumns(where, context);

    // 绑定 START WHIT 条件参数
    SQLExpr startWith = queryBlock.getStartWith();
    parseWhereColumns(startWith, context);
  }

  private void parseShardTableJoinIdentifier(OracleSelectJoin selectJoin,Set<String> shardTableIdentifiers){
    SQLTableSource right = selectJoin.getRight();
    SQLTableSource left = selectJoin.getLeft();
    if(right instanceof OracleSelectTableReference){
      addShardTableIdentifiers((OracleSelectTableReference) right,shardTableIdentifiers);
    }
    if(left instanceof OracleSelectTableReference){
      addShardTableIdentifiers((OracleSelectTableReference) left,shardTableIdentifiers);
    }else if(left instanceof OracleSelectJoin){
      parseShardTableJoinIdentifier((OracleSelectJoin) left,shardTableIdentifiers);
    }
  }

  private void addShardTableIdentifiers(OracleSelectTableReference reference,Set<String> shardTableIdentifiers){
    String tableName = reference.getName().getSimpleName();
    if (customTableSet.contains(tableName.toUpperCase())) {
      shardTableIdentifiers.add(reference.getAlias());
    }
  }

  // 解析 WHERE 条件中的字段（递归遍历表达式）
  private void parseWhereColumns(SQLExpr expr,SQLParseContext context) {
    if (expr instanceof SQLBinaryOpExpr) {
      SQLBinaryOpExpr binaryExpr = (SQLBinaryOpExpr) expr;
      if (binaryExpr.toString().contains("?")) {
        if(!(binaryExpr.getRight() instanceof SQLQueryExpr)){
          parseWhereColumns(binaryExpr.getLeft(), context);
        }
        parseWhereColumns(binaryExpr.getRight(), context);
      }
    }
    else if (expr instanceof SQLIdentifierExpr) {
      putColumnValues(context,((SQLIdentifierExpr) expr).getName());
    }
    else if (expr instanceof SQLInListExpr){
      parseWhereColumns(((SQLInListExpr) expr).getExpr(), context);
    }
    else if (expr instanceof SQLPropertyExpr){
      Set<String> shardTableIdentifiers = context.getShardTableIdentifiers();
      if(shardTableIdentifiers.contains(((SQLPropertyExpr) expr).getOwnernName())){
        putColumnValues(context,((SQLPropertyExpr) expr).getName());
      }else {
        context.getAndIncrementParamIndex();
      }
    }else if(expr instanceof SQLQueryExpr){
      SQLSelectQueryBlock queryBlock = ((SQLQueryExpr) expr).getSubQuery().getQueryBlock();
      handleSelect(queryBlock,context);
    }else if(expr instanceof SQLBetweenExpr){
      putColumnValues(context,((SQLPropertyExpr) ((SQLBetweenExpr) expr).testExpr).getName());
      context.getAndIncrementParamIndex();
    }
  }
  private void putColumnValues(SQLParseContext context,String columnName){
    Map<String, String> columnValues = context.getColumnValues();
    List<Object> parameters = context.getParameters();
    Object value = parameters.get(context.getAndIncrementParamIndex());
    columnValues.put(columnName,String.valueOf(value));
  }

  // 获取参数值列表（支持 Map、POJO、单个值）
  private List<Object> getParameterValues(BoundSql boundSql,SQLParseContext context) {
    Object parameterObject = boundSql.getParameterObject();
    List<Object> parameters = new ArrayList<>();
    if (parameterObject == null) {
      return parameters;
    }

    try {
      List<ParameterMapping> parameterMappings = boundSql.getParameterMappings();

      for (ParameterMapping parameterMapping : parameterMappings) {
        if (TypeUtil.isPrimitiveOrWrapperType(parameterObject)) {
          parameters.add(parameterObject);
        }
        else {
          String property = parameterMapping.getProperty();
          JSONObject object = (JSONObject) JSONObject.toJSON(parameterObject);
          if(property.startsWith("__frch_")) {
            String[] split = property.split("\\.");
            String element = split[0];
            if (element.endsWith("_0")) {
              String alia = context.getListAlias().getFirst();
              String listAlias = alia == null ? "list" : alia;
              JSONArray list = object.getJSONArray(listAlias);
              Object obj = list.get(0);
              if(TypeUtil.isPrimitiveOrWrapperType(obj)) {
                parameters.add(obj);
              }else {
                String field = split[1];
                JSONObject jsonObject = (JSONObject) JSONObject.toJSON(obj);
                parameters.add(jsonObject.get(field));
              }
            }
          }else {
            String value = object.getString(parameterMapping.getProperty());
            parameters.add(value);
          }
        }
      }
    }
    catch (Exception e) {
      throw new RuntimeException("解析参数失败", e);
    }
    return parameters;
  }

  @Override
  public Object plugin(Object target) {
    return Plugin.wrap(target, this);
  }

  @Override
  public void setProperties(Properties properties) {
    Interceptor.super.setProperties(properties);
  }

  private int countPlaceholderNum(SQLSelectItem selectItem) {
    String item = selectItem.toString();
    int count = 0;
    for (char c : item.toCharArray()) {
      if (c == '?') {
        count++;
      }
    }
    return count;
  }

  private void replaceSql(BoundSql boundSql,String newSql){
    try {
      Field sqlField = BoundSql.class.getDeclaredField("sql");
      sqlField.setAccessible(true);
      sqlField.set(boundSql, newSql);
    } catch (NoSuchFieldException | IllegalAccessException e) {
      throw new RuntimeException("分表SQL替换失败！");
    }
  }
}
