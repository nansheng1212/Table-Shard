package com.iwhalecloud.shard;

import com.iwhalecloud.shard.strategy.CustomShardStrategy;
import com.iwhalecloud.shard.strategy.DateShardStrategy;
import com.iwhalecloud.shard.strategy.ShardStrategyFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class TableShardStrategyAutoConfiguration {
  @Bean
  public ShardStrategyFactory shardStrategyFactory(){
    return new ShardStrategyFactory();
  }

  @Bean
  public CustomShardStrategy customShardStrategy() {
    return new CustomShardStrategy();
  }
  @Bean
  public DateShardStrategy dateShardStrategy() {
    return new DateShardStrategy();
  }
}
