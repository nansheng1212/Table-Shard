package com.iwhalecloud.testdemo.mapper;

import com.iwhalecloud.testdemo.entity.UserLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户日志Mapper - 测试日期分表（按天分表）
 * 
 * @author test
 */
@Mapper
public interface UserLogMapper {
    
    /**
     * 插入用户日志 - 自动路由到对应日期的分表
     * 
     * @param userLog 用户日志对象
     * @return 影响行数
     */
    int insert(UserLog userLog);
    
    /**
     * 根据用户ID查询日志 - 自动路由到对应日期的分表
     * 
     * @param userId 用户ID
     * @return 日志列表
     */
    List<UserLog> selectByUserId(@Param("userId") Long userId);
    
    /**
     * 根据ID查询日志
     * 
     * @param id 日志ID
     * @return 日志对象
     */
    UserLog selectById(@Param("id") Long id);
    
    /**
     * 更新日志内容
     * 
     * @param id 日志ID
     * @param content 新内容
     * @return 影响行数
     */
    int updateContent(@Param("id") Long id, @Param("content") String content);
    
    /**
     * 删除日志
     * 
     * @param id 日志ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Long id);
}

