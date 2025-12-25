package com.iwhalecloud.shard.config;

import com.iwhalecloud.shard.strategy.ShardStrategyEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.regex.Pattern;

@Getter
@Setter
public abstract class TableShardConfig {
  protected String tableName;
  protected ShardStrategyEnum strategy;
  protected String actualDataNodes;
  protected Pattern tableNamePattern;

  public void init() {
    tableNamePattern = Pattern.compile("\\b" + tableName + "\\b",Pattern.CASE_INSENSITIVE);
    this.initConfig();
  }

  protected abstract void initConfig();
}
