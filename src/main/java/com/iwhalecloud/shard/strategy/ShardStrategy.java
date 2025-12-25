package com.iwhalecloud.shard.strategy;

import com.iwhalecloud.shard.param.ShardParam;

public interface ShardStrategy {
  ShardStrategyEnum getType();
  String getShardTableName(ShardParam param);
}
