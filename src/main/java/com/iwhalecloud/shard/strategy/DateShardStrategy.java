package com.iwhalecloud.shard.strategy;

import com.iwhalecloud.shard.param.DateShardParam;
import com.iwhalecloud.shard.param.ShardParam;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
public class DateShardStrategy implements ShardStrategy {
  @Override
  public ShardStrategyEnum getType() {
    return ShardStrategyEnum.DATE;
  }

  @Override
  public String getShardTableName(ShardParam param) {
    DateShardParam dateParam = (DateShardParam) param;

    String shardTablePrefix = dateParam.getShardTablePrefix();
    String dateFormat = dateParam.getDateFormat();

    LocalDate now = LocalDate.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern(dateFormat);
    String dateStr = now.format(formatter);

    return shardTablePrefix + dateStr;
  }
}
