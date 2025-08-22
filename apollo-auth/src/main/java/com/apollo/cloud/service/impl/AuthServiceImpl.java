package com.apollo.cloud.service.impl;

import com.apollo.cloud.entity.TokenData;
import com.apollo.cloud.entity.UserDetail;
import com.apollo.cloud.entity.dao.LoginDao;
import com.apollo.cloud.mapper.UserDetailMapper;
import com.apollo.cloud.service.AuthService;
import com.apollo.cloud.utils.JWTUtils;
import com.auth0.jwt.interfaces.Claim;
import com.mybatisflex.core.query.QueryChain;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

import static com.apollo.cloud.entity.table.UserDetailTableDef.USER_DETAIL;
import static com.apollo.cloud.entity.table.UserInfoTableDef.USER_INFO;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/3 下午6:38
 */
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserDetailMapper userDetailMapper;

    @Override
    public String login(LoginDao loginDao) {
        TokenData tokenData = QueryChain.of(userDetailMapper)
                .select(USER_DETAIL.ACCOUNT
                        ,USER_DETAIL.PASSWORD
                        ,USER_DETAIL.USER_ID
                        ,USER_INFO.ONLY_ID)
                .from(USER_DETAIL).as("ud")
                .leftJoin(USER_INFO.as("ui")).on(USER_DETAIL.USER_ID.eq(USER_INFO.ID))
                .where(
                        USER_DETAIL.ACCOUNT.eq(loginDao.getAccount())
                                .and(USER_DETAIL.PASSWORD.eq(loginDao.getPassword()))
                )

                .oneAs(TokenData.class);
//        System.out.println(userDetail.toString());
        if (tokenData==null) {
            return null;
        }
        return JWTUtils.createToken(tokenData);
    }

    @Override
    public Boolean verifyJWT(String jwt) {
        Map<String, Claim> map;
        try {
            map = JWTUtils.verifyToken(jwt);
        } catch (Exception j) {//jwt解析失败
            return false;
        }
//        String account = map.get("account").asString();
//        String password = map.get("password").asString();
        if (map == null) {
            return false;
        }
        Integer userId = QueryChain.of(userDetailMapper)
                .select(USER_DETAIL.USER_ID)
                .from(USER_DETAIL)
                .where(USER_DETAIL.ACCOUNT.eq(map.get("account").asString()).and(USER_DETAIL.PASSWORD.eq(map.get("password").asString()))).oneAs(Integer.class);
        return userId != null;
    }


}
