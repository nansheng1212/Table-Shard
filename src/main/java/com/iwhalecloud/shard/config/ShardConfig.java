package com.iwhalecloud.shard.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Setter
@Getter
@Component
@ConfigurationProperties(prefix = "sharding")
public class ShardConfig {
  private List<CustomTableShardConfig> customTableShardConfigs = new ArrayList<>();
  private List<DateConfigShardConfig> dateConfigShardConfigs = new ArrayList<>();
  private final Map<String, TableShardConfig> shardTables = new HashMap<>();

  @PostConstruct
  public void init() {
    List<TableShardConfig> allConfigs = new ArrayList<>();
    allConfigs.addAll(customTableShardConfigs);
    allConfigs.addAll(dateConfigShardConfigs);
    for (TableShardConfig config : allConfigs) {
      config.init();
      shardTables.put(config.getTableName(), config);
    }
  }
}
