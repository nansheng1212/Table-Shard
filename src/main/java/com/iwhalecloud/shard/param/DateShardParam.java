package com.iwhalecloud.shard.param;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DateShardParam extends ShardParam {
  private String dateFormat;
  private String shardTablePrefix;
}
