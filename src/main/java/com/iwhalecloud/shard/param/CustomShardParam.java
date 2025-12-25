package com.iwhalecloud.shard.param;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
public class CustomShardParam extends ShardParam{
  public List<String> shardTables;
  public Map<String,String> shardColumnValue;
}
