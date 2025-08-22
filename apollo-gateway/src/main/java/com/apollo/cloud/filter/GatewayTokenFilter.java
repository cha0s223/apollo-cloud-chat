package com.apollo.cloud.filter;

import com.apollo.cloud.entity.constant.GatewayFilterConstant;
import com.apollo.cloud.resp.Result;
import com.apollo.cloud.resp.ReturnCodeEnum;
import com.apollo.cloud.utils.JWTUtils;
import com.auth0.jwt.interfaces.Claim;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Map;


/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/10 下午7:19
 */
@Component
public class GatewayTokenFilter implements GlobalFilter, Ordered {


    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        String path = request.getURI().getPath();
        ServerHttpRequest.Builder mutate = request.mutate();
        mutate.header(GatewayFilterConstant.FILTER_KEY_NAME, GatewayFilterConstant.FILTER_KEY_SECRET);
//        request.getHeaders().set(GatewayFilterConstant.FILTER_KEY_NAME,GatewayFilterConstant.FILTER_KEY_SECRET);
        // 白名单路径，不需要验证的服务
        if (
                path.startsWith("/apollo-cloud-auth/auth")
                        ||path.startsWith("/apollo-cloud-user/images")
                        ||path.startsWith("/apollo-cloud-chat/ws")
                        ||path.startsWith("/apollo-cloud-chat/uploads")
        ) {
            return chain.filter(exchange.mutate().request(mutate.build()).build());
        }

        // 从请求头获取 Token
        String token = request.getHeaders().getFirst("token");

        if (token == null || !isValidToken(token)) {
            return unauthorizedResponse(exchange);
        }
        return chain.filter(exchange.mutate().request(mutate.build()).build());
    }

    private boolean isValidToken(String token) {
        // 在这里实现你的 token 校验逻辑，例如对比一个固定值或解析 JWT（示例为固定值判断）
        Map<String, Claim> map;
        try {
            map = JWTUtils.verifyToken(token);
        } catch (Exception j) {//jwt解析失败
            return false;
        }
        if (map == null) {
            return false;
        }
        return map.get("account") != null && map.get("password") != null;
    }

    private Mono<Void> unauthorizedResponse(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);

        // 调用你统一的错误返回方法
        Result<Object> result = Result.fail(ReturnCodeEnum.RC401.getCode(), ReturnCodeEnum.RC401.getMessage());
        byte[] bytes;
        try {
            bytes = objectMapper.writeValueAsBytes(result);
        } catch (Exception e) {
            // 序列化失败则使用简单的字符串返回
            bytes = "{\"code\":\"401\",\"message\":\"Unauthorized\"}".getBytes(StandardCharsets.UTF_8);
        }
        return response.writeWith(Mono.just(response.bufferFactory().wrap(bytes)));
    }

    @Override
    public int getOrder() {
        // 数值越小，优先级越高
        return -1;
    }
}
