package com.apollo.cloud;

import com.ctrip.framework.apollo.spring.annotation.EnableApolloConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/10 下午12:44
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableApolloConfig
public class ApolloGateWayApplication {
    public static void main(String[] args) {
        SpringApplication.run(ApolloGateWayApplication.class, args);
    }
}
