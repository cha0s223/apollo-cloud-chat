package com.apollo.cloud.utils;

import com.apollo.cloud.entity.TokenData;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.Claim;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/3 下午5:07
 */

@Slf4j
public class JWTUtils {


    private final static String SECRET="ed124!@^#dda22$%^1";

    /**
     * 过期时间
     **/
    private final static Long EXPIRATION=1800L;//单位为秒


    /**
     * 生成用户token,设置token超时时间
     */
    public static String createToken(TokenData tokenData) {
        //过期时间
        Date expireDate = new Date(System.currentTimeMillis() + EXPIRATION * 1000);
        Map<String, Object> map = new HashMap<>();
        map.put("alg", "HS256");
        map.put("typ", "JWT");
        return JWT.create()
                .withHeader(map)// 添加头部
                //可以将基本信息放到claims中
                .withClaim("account", tokenData.getAccount())
                .withClaim("password",tokenData.getPassword())
                .withClaim("id", tokenData.getUserId())
                .withClaim("onlyId", tokenData.getOnlyId())
                .withExpiresAt(expireDate) //超时设置,设置过期的日期
                .withIssuedAt(new Date()) //签发时间
                .sign(Algorithm.HMAC256(SECRET));
    }

    /**
     * 校验token并解析token
     */
    public static Map<String, Claim> verifyToken(String token) {
        DecodedJWT jwt = null;
        try {
            JWTVerifier verifier = JWT.require(Algorithm.HMAC256(SECRET)).build();
            jwt = verifier.verify(token);
            if (jwt.getExpiresAt().before(new Date())){
                return null;
            }
            //decodedJWT.getClaim("属性").asString()  获取负载中的属性值

        } catch (Exception e) {
            log.error(e.getMessage());
            log.error("token解码异常");
            //解码异常则抛出异常
            return null;
        }
        return jwt.getClaims();
    }
}
