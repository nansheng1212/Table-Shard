package com.iwhalecloud.shard.strategy;

import com.iwhalecloud.shard.param.CustomShardParam;
import com.iwhalecloud.shard.param.ShardParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class CustomShardStrategy implements ShardStrategy {
  @Override
  public ShardStrategyEnum getType() {
    return ShardStrategyEnum.CUSTOM;
  }

  @Override
  public String getShardTableName(ShardParam param) {
    CustomShardParam shardParam = (CustomShardParam) param;
    List<String> shardTables = shardParam.getShardTables();
    Map<String, String> columnValues = shardParam.getShardColumnValue();
    String regionCode = null;

    //提取分片信息
    if (columnValues.containsKey("SEGM_ID")) {
      String id = String.valueOf(columnValues.get("SEGM_ID"));
      regionCode = id.substring(5, 9);
    }else if (columnValues.containsKey("OLD_ID_EQP")) {
      String id = String.valueOf(columnValues.get("OLD_ID_EQP"));
      regionCode = id.substring(0, 4);
    }else if (columnValues.containsKey("REGION_ID")) {
      String id = String.valueOf(columnValues.get("REGION_ID"));
      if(id.length()>=4){
        regionCode = id.substring(id.length()-4);
      }else {
        throw new IllegalArgumentException("REGION_ID字段有误===》"+id);
      }
    }

    // 路由到目标表
    if (regionCode != null) {
      for (String targetTable : shardTables) {
        if(targetTable.endsWith(regionCode)){
          return targetTable;
        }
      }
    }
    throw new IllegalArgumentException("分片键缺失或无效");
  }
}
