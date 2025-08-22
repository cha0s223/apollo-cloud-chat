package com.apollo.cloud.interceptor;

import com.apollo.cloud.utils.JWTUtils;
import com.auth0.jwt.interfaces.Claim;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import java.util.List;
import java.util.Map;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/25 上午10:27
 */
public class JwtHandshakeInterceptor implements HandshakeInterceptor {
    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
        String[] protocols = request.getHeaders().get("Sec-WebSocket-Protocol").getFirst().split(",");
        if (protocols != null && protocols.length >= 2) {
            String token = protocols[0];
            String onlyId = protocols[1];
            // 验证 token 是否有效
            Map<String, Claim> map = JWTUtils.verifyToken(token);
            String account = null;
            if (map != null) {
                account = map.get("account").asString();
            }
            String password = null;
            if (map != null) {
                password = map.get("password").asString();
            }
            if (account != null && password != null) {
                attributes.put("onlyId", onlyId);
                // 把 token 作为子协议返回给客户端，完成协议协商
                response.getHeaders().set("Sec-WebSocket-Protocol", token);
                return true;
            }
        }
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        return false;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler, Exception exception) {

    }
}
