package com.dfl.aihrsystem.handler;

import com.dfl.aihrsystem.common.ApiResponse;
import com.dfl.aihrsystem.constant.MessageConstant;
import com.dfl.aihrsystem.exception.BaseException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器，处理项目中抛出的业务异常
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 捕获业务异常
     * @param ex
     * @return
     */
    @ExceptionHandler
    public ApiResponse<Void> exceptionHandler(BaseException ex){
        log.error("异常信息：{}", ex.getMessage());
        return ApiResponse.error(ex.getMessage());
    }

    @ExceptionHandler
    public  ApiResponse<Void> DuplicateExceptionHandler(DuplicateKeyException e){
        if(e.getMessage().contains("Duplicate entry")){
            log.error("程序出现DuplicateExceptionHandler");
            String message = e.getMessage();
            int index = message.indexOf("Duplicate entry");
            String errmsg = message.substring(index);
            String[] arr = errmsg.split(" ");
            return ApiResponse.error(arr[2] + MessageConstant.ALREADY_EXISTS);
        }
        else{
            System.out.println(e.getMessage());
            return ApiResponse.error(MessageConstant.UNKNOWN_ERROR);
        }
    }
}
