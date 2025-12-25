package com.iwhalecloud.shard.util;

import org.apache.ibatis.plugin.Plugin;
import org.springframework.aop.framework.Advised;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;

/**
 * 反射工具类
 */
public class ReflectionUtils {

  /**
   * 获取指定路径值  a.b.c
   * @param target 目标
   * @param fieldName 路径
   * @return 对象
   */
  public static Object getFieldValue(Object target, String fieldName) {
    try {
      target = unwrapProxy(target);
      String[] fields = fieldName.split("\\.");
      Object value = target;
      for (String field : fields) {
        value = getSingleFieldValue(value, field);
      }
      return value;
    } catch (Exception e) {
      throw new RuntimeException("Error getting field value: " + fieldName, e);
    }
  }

  /**
   * 剥离代理对象 可能有多层
   * @param proxy 代理对象
   * @return 对象
   * @throws Exception 异常
   */
  public static Object unwrapProxy(Object proxy)throws Exception {
    while (proxy instanceof Advised || Proxy.isProxyClass(proxy.getClass())) {
      proxy = unwrap(proxy);
    }
    return proxy;
  }

  /**
   * 剥离对象
   * @param proxy 代理对象
   * @return 对象
   * @throws Exception 异常
   */
  public static Object unwrap(Object proxy) throws Exception {
    if (proxy instanceof Advised) {
      // Spring AOP 代理
      Advised advised = (Advised) proxy;
      return advised.getTargetSource().getTarget();
    } else if (Proxy.isProxyClass(proxy.getClass())) {
      // JDK 动态代理
      InvocationHandler handler = Proxy.getInvocationHandler(proxy);
      if (handler instanceof Plugin) {
        return getSingleFieldValue(handler, "target");
      }
    }
    return proxy; // 非代理对象直接返回
  }

  private static Object getSingleFieldValue(Object target, String fieldName) {
    if (target == null) {
      return null;
    }
    try {
      Field field = findField(target.getClass(), fieldName);
      field.setAccessible(true);
      return field.get(target);
    } catch (Exception e) {
      throw new RuntimeException("Error getting single field value: " + fieldName, e);
    }
  }

  private static Field findField(Class<?> clazz, String fieldName) {
    try {
      return clazz.getDeclaredField(fieldName);
    } catch (NoSuchFieldException e) {
      if (clazz.getSuperclass() != null) {
        return findField(clazz.getSuperclass(), fieldName);
      }
      throw new RuntimeException("Field not found: " + fieldName, e);
    }
  }
}
