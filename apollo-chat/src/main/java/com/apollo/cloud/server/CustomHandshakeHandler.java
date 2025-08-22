package com.apollo.cloud.server;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import java.security.Principal;
import java.util.Map;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/25 上午11:49
 */
public class CustomHandshakeHandler extends DefaultHandshakeHandler {
    @Override
    protected Principal determineUser(ServerHttpRequest request, WebSocketHandler wsHandler, Map<String, Object> attributes) {
        // 假设 onlyId 已通过拦截器放入 attributes 中，或者从 request 中获取
        String onlyId = (String) attributes.get("onlyId");
        System.out.println(onlyId);
        if (onlyId == null && request instanceof ServletServerHttpRequest) {
            HttpServletRequest servletRequest = ((ServletServerHttpRequest) request).getServletRequest();
            // 如从 session、cookie 或 header 中获取（这里为示例，从 header 中获取）
            onlyId = servletRequest.getHeader("onlyId");
        }

        final String userId = onlyId != null ? onlyId : "anonymous";
        return () -> userId;
    }
}
