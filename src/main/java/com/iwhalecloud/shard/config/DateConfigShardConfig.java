package com.iwhalecloud.shard.config;

import com.iwhalecloud.shard.param.DateShardParam;
import lombok.Getter;
import lombok.Setter;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Getter
@Setter
public class DateConfigShardConfig extends TableShardConfig{
  private String dateFormat;
  private String shardTablePrefix;
  private DateShardParam dateShardParam;
  private static final Pattern pattern = Pattern.compile("(\\w+)\\$->\\{(?i)(yyyy|yyyymm|yyyymmdd)}");

  @Override
  public void initConfig() {
    parseActualDataNodes();
    initDateShardParam();
  }
  private void parseActualDataNodes(){
    Matcher matcher = pattern.matcher(actualDataNodes);
    if(matcher.find()){
      shardTablePrefix = matcher.group(1);
      dateFormat = matcher.group(2);
    }
  }
  private void initDateShardParam(){
    dateShardParam=new DateShardParam();
    dateShardParam.setDateFormat(dateFormat);
    dateShardParam.setShardTablePrefix(shardTablePrefix);
  }
}
