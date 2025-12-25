package com.iwhalecloud.testdemo.service;

import com.iwhalecloud.testdemo.entity.UserLog;
import com.iwhalecloud.testdemo.mapper.UserLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 用户日志服务 - 测试日期分表（按天分表）
 * 
 * @author test
 */
@Service
public class UserLogService {

    @Autowired
    private UserLogMapper userLogMapper;

    /**
     * 创建用户日志
     * 
     * @param userId 用户ID
     * @param actionType 操作类型
     * @param content 操作内容
     * @return 日志ID
     */
    public Long createLog(Long userId, String actionType, String content) {
        UserLog log = new UserLog();
        log.setUserId(userId);
        log.setActionType(actionType);
        log.setContent(content);
        log.setCreateTime(new Date());
        
        userLogMapper.insert(log);
        return log.getId();
    }

    /**
     * 查询用户日志列表
     * 
     * @param userId 用户ID
     * @return 日志列表
     */
    public List<UserLog> getUserLogs(Long userId) {
        return userLogMapper.selectByUserId(userId);
    }

    /**
     * 根据ID查询日志
     * 
     * @param id 日志ID
     * @return 日志对象
     */
    public UserLog getLogById(Long id) {
        return userLogMapper.selectById(id);
    }

    /**
     * 更新日志内容
     * 
     * @param id 日志ID
     * @param content 新内容
     */
    public void updateLogContent(Long id, String content) {
        userLogMapper.updateContent(id, content);
    }

    /**
     * 删除日志
     * 
     * @param id 日志ID
     */
    public void deleteLog(Long id) {
        userLogMapper.deleteById(id);
    }
}

