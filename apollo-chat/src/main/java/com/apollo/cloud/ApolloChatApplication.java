package com.apollo.cloud;

import com.apollo.cloud.annotation.EnableGatewayFilter;
import com.ctrip.framework.apollo.spring.annotation.EnableApolloConfig;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/14 下午4:53
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableApolloConfig
@MapperScan("com.apollo.cloud.mapper")
@EnableGatewayFilter
public class ApolloChatApplication {
    public static void main(String[] args) {
        SpringApplication.run(ApolloChatApplication.class, args);
    }
}
