package com.apollo.cloud.service;

import com.apollo.cloud.entity.dao.LoginDao;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/3 下午6:38
 */
public interface AuthService {
    String login(LoginDao loginDao);

    Boolean verifyJWT(String jwt);
}
