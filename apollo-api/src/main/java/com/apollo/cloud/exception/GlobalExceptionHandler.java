package com.apollo.cloud.exception;



import com.apollo.cloud.resp.Result;
import com.apollo.cloud.resp.ReturnCodeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(value = Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<String> exceptionHandler(Exception e){
        System.out.println("----GlobalExceptionHandler");
        e.printStackTrace();
        log.error("全局异常信息：{}", e.getMessage(),e);
        return Result.fail(ReturnCodeEnum.RC505.getCode(), ReturnCodeEnum.RC505.getMessage());
    }
}
