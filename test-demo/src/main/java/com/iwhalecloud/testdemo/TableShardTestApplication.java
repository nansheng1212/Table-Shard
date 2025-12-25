package com.iwhalecloud.testdemo;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 分表插件测试项目启动类
 * 
 * @author test
 */
@SpringBootApplication
@MapperScan("com.iwhalecloud.testdemo.mapper")
public class TableShardTestApplication {

    public static void main(String[] args) {
        SpringApplication.run(TableShardTestApplication.class, args);
        System.out.println("========================================");
        System.out.println("分表插件测试项目启动成功！");
        System.out.println("访问地址: http://localhost:8080");
        System.out.println("========================================");
    }
}

