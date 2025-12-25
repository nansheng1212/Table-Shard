package com.iwhalecloud.shard;


import com.iwhalecloud.shard.config.ShardConfig;
import com.iwhalecloud.shard.strategy.ShardStrategyFactory;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Signature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.sql.Connection;

/**
 * 兼容老版本mybatis <3.4.0
 */
@Intercepts({
@Signature(
type = StatementHandler.class,
method = "prepare",
args = {Connection.class}
)
})
@Component
public class MybatisStatementInterceptorLegacy extends MybatisStatementInterceptor {

  /**
   * 主动声明构造注入
   * @param shardConfig 分表配置
   * @param strategyFactory 策略工厂
   */
  @Autowired
  public MybatisStatementInterceptorLegacy(ShardConfig shardConfig, ShardStrategyFactory strategyFactory) {
    super(shardConfig, strategyFactory);
  }
}
