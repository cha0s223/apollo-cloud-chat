package com.apollo.cloud.filter;

import com.alibaba.fastjson2.JSONObject;
import com.apollo.cloud.entity.constant.GatewayFilterConstant;
import com.apollo.cloud.resp.Result;
import com.apollo.cloud.resp.ReturnCodeEnum;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/11 上午10:31
 */
public class GatewayFilter implements Filter {


    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        Filter.super.init(filterConfig);
        System.out.println("init gateway filter");
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest)servletRequest;
        String gateway = request.getHeader(GatewayFilterConstant.FILTER_KEY_NAME);
        System.out.println(gateway);
        if(gateway == null || gateway.equals("") || !gateway.equals(GatewayFilterConstant.FILTER_KEY_SECRET)){
            System.out.println("======无权访问=======");
            servletResponse.setCharacterEncoding("UTF-8");
            servletResponse.getWriter().write(JSONObject.toJSONString(Result.fail(ReturnCodeEnum.NOT_PASS_GATEWAY.getCode(), ReturnCodeEnum.NOT_PASS_GATEWAY.getMessage())));
            return;
        }
        filterChain.doFilter(servletRequest, servletResponse);
    }

    @Override
    public void destroy() {
        Filter.super.destroy();
        System.out.println("destroy gateway filter");
    }
}
