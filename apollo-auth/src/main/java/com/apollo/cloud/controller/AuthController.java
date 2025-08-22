package com.apollo.cloud.controller;

import com.apollo.cloud.entity.dao.LoginDao;
import com.apollo.cloud.resp.Result;
import com.apollo.cloud.resp.ReturnCodeEnum;
import com.apollo.cloud.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @FileName apollo-cloudchat
 * @Description
 * @Author chaos
 * @Date 2025/3/3 下午12:49
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private HttpServletRequest request;

    @PostMapping("/login")
    public Result<String> login(@RequestBody LoginDao loginDao) {
        String jwtString = authService.login(loginDao);
        return jwtString!=null
                ?Result.success(jwtString)
                :Result.fail(ReturnCodeEnum.USERNAME_OR_PASSWORD_ERROR.getCode(),ReturnCodeEnum.USERNAME_OR_PASSWORD_ERROR.getMessage());
    }

    @GetMapping("/jwt")
    public Result<String> authJWT() {
        String jwt = request.getHeader("token");
        System.out.println(jwt);
        Boolean result = authService.verifyJWT(jwt);
        return result ?
                Result.success("令牌认证成功"):
                Result.fail(ReturnCodeEnum.INVALID_TOKEN.getCode(), ReturnCodeEnum.INVALID_TOKEN.getMessage());
    }
}
