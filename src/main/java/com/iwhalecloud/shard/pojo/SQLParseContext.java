package com.iwhalecloud.shard.pojo;

import com.alibaba.fastjson.JSONObject;
import com.iwhalecloud.shard.annotation.CustomShard;
import com.iwhalecloud.shard.util.ReflectionUtils;
import com.iwhalecloud.shard.util.TypeUtil;
import lombok.Data;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.MappedStatement;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Data
public class SQLParseContext {
  private int paramIndex;
  private Map<String, String> columnValues = new HashMap<>();
  private List<Object> parameters;
  private LinkedList<String> listAlias = new LinkedList<>();
  private Set<String> shardTableIdentifiers;
  private boolean isParse;

  public void addParamIndex(int paramIndex) {
    this.paramIndex += paramIndex;
  }
  public int getAndIncrementParamIndex() {
    return this.paramIndex++;
  }

  public void loadCustomContext(StatementHandler statementHandler){
    try {
      MappedStatement mappedStatement = (MappedStatement) ReflectionUtils.getFieldValue(statementHandler,"delegate.mappedStatement");
      // 获取方法信息
      String methodId = mappedStatement.getId();
      String className = methodId.substring(0, methodId.lastIndexOf("."));
      String methodName = methodId.substring(methodId.lastIndexOf(".") + 1);
      if (methodId.endsWith("_COUNT")) {
        methodName=methodName.substring(0,methodName.lastIndexOf("_"));
      }
      // 加载 Mapper 接口类
      Class<?> mapperClass = Class.forName(className);
      Method method = getMapperMethod(mapperClass,methodName);
      Parameter[] parameters = method.getParameters();
      for (Parameter parameter : parameters) {
        CustomShard customShard = parameter.getDeclaredAnnotation(CustomShard.class);
        if (customShard != null) {
          Object parameterObject = statementHandler.getBoundSql().getParameterObject();
          String column = customShard.column();
          String property = customShard.property();
          if(TypeUtil.isPrimitiveOrWrapperType(parameterObject)){
            columnValues.put(column, parameterObject.toString());
          }else {
            JSONObject object = (JSONObject) JSONObject.toJSON(parameterObject);
            String value = object.getString(property);
            columnValues.put(column, value);
          }
          this.isParse = true;
          return;
        }
        Class<?> type = parameter.getType();
        if (List.class.isAssignableFrom(type) || type.isArray()) {
          Param param = parameter.getDeclaredAnnotation(Param.class);
          if (param != null) {
            listAlias.add(param.value());
          }
        }
      }
    }
    catch (ClassNotFoundException e) {
      throw new RuntimeException("找不到指定Mapper类！");
    }
  }

  private Method getMapperMethod(Class<?> clazz, String methodName) {
    for (Method declaredMethod : clazz.getDeclaredMethods()) {
      if(declaredMethod.getName().equals(methodName)){
        return declaredMethod;
      }
    }
    throw new RuntimeException("反射获取方法失败！");
  }
}
