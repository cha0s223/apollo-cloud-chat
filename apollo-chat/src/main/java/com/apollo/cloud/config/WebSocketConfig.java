package com.apollo.cloud.config;

import com.apollo.cloud.interceptor.JwtHandshakeInterceptor;
import com.apollo.cloud.server.ChatWebSocketHandler;
import com.apollo.cloud.server.CustomHandshakeHandler;
import com.apollo.cloud.server.MyWebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/25 上午10:35
 */
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    @Autowired
    private MyWebSocketHandler myWebSocketHandler;

    @Autowired
    private ChatWebSocketHandler chatWebSocketHandler;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry
//                .addHandler(myWebSocketHandler, "/ws")
                .addHandler(chatWebSocketHandler, "/ws")
                .addInterceptors(new JwtHandshakeInterceptor())
                .setHandshakeHandler(new CustomHandshakeHandler())
                .setAllowedOrigins("*"); // 根据需求配置允许的跨域策略
    }
}
