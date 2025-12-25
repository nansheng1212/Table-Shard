package com.iwhalecloud.shard.strategy;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class ShardStrategyFactory implements ApplicationContextAware {
  private Map<ShardStrategyEnum, ShardStrategy> shardStrategyBeanMap;

  /**
   * 从IOC容器中加载所有注入的ShardStrategy实现类
   * @param applicationContext IOC容器
   * @throws BeansException 异常
   */
  @Override
  public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
    Map<String, ShardStrategy> map = applicationContext.getBeansOfType(ShardStrategy.class);
    shardStrategyBeanMap = new HashMap<>();
    for (Map.Entry<String, ShardStrategy> entry : map.entrySet()) {
      shardStrategyBeanMap.put(entry.getValue().getType(), entry.getValue());
    }
  }
  /**
   * 根据枚举值获取对应的实现类
   * @param shardStrategyEnum  ShardStrategy实现枚举
   * @return  对应类型的实现类
   * @param <T> 实现类的泛型
   */
  @SuppressWarnings("unchecked")
  public <T extends ShardStrategy> T getServiceMode(ShardStrategyEnum shardStrategyEnum) {
    return (T) shardStrategyBeanMap.get(shardStrategyEnum);
  }
}
