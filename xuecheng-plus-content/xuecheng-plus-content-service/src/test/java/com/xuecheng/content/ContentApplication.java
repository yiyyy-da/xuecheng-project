package com.xuecheng.content;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableFeignClients(basePackages={"com.xuecheng.content.feignclient"})
@SpringBootApplication(scanBasePackages = {"com.xuecheng.content", "com.xuecheng.messagesdk"})
@MapperScan(basePackages = {"com.xuecheng.content.mapper","com.xuecheng.messagesdk.mapper"})
public class ContentApplication {
    public static void main(String[] args) {
        SpringApplication.run(ContentApplication.class, args);
    }
}