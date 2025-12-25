package com.iwhalecloud.testdemo.entity;

import lombok.Data;
import java.util.Date;

/**
 * 用户日志实体类 - 用于测试日期分表
 * 
 * @author test
 */
@Data
public class UserLog {
    /**
     * 日志ID
     */
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 操作类型
     */
    private String actionType;
    
    /**
     * 操作内容
     */
    private String content;
    
    /**
     * 创建时间
     */
    private Date createTime;
}

