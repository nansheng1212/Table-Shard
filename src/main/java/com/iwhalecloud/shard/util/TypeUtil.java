package com.iwhalecloud.shard.util;

/**
 * 类型判断工具类
 */
public class TypeUtil {
  public static boolean isPrimitiveOrWrapperType(Object obj) {
    Class<?> clazz = obj.getClass();
    // 检查是否是基础类型及其包装类
    return clazz.isPrimitive() ||
    clazz == String.class ||
    clazz == Integer.class ||
    clazz == Long.class ||
    clazz == Boolean.class ||
    clazz == Double.class ||
    clazz == Float.class ||
    clazz == Byte.class ||
    clazz == Short.class ||
    clazz == Character.class;
  }
}
