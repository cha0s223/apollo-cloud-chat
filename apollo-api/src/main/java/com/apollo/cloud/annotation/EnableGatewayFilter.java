package com.apollo.cloud.annotation;


import com.apollo.cloud.filter.GatewayFilter;
import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/11 上午10:31
 */

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Import({GatewayFilter.class})
@Inherited
public @interface EnableGatewayFilter {
}
