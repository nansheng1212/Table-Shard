package com.iwhalecloud.shard.config;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Getter
@Setter
public class CustomTableShardConfig extends TableShardConfig{
  private String shardColumns;
  private List<String> shardTables;
  private static final Pattern pattern = Pattern.compile("(\\w+)\\$->\\{(\\d+)\\.\\.(\\d+)}");

  @Override
  public void initConfig() {
    shardTables=parseRange(actualDataNodes);
  }

  /**
   * 获取Table分片列表
   * @param input 所有table节点
   * @return Table分片列表
   */
  public List<String> parseRange(String input) {
    List<String> result = new ArrayList<>();
    Matcher matcher = pattern.matcher(input);

    if (matcher.find()) {
      String prefix = matcher.group(1);
      int start = Integer.parseInt(matcher.group(2));
      int end = Integer.parseInt(matcher.group(3));

      for (int i = start; i <= end; i++) {
        result.add(prefix + i);
      }
    }
    return result;
  }
}
