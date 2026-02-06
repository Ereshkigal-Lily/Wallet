package com.example.config;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import com.example.common.BusinessException;
import com.example.common.ResponseCodeEnum;
import com.example.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 * 处理业务异常、Sa-Token相关异常和其他系统异常
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public Result<String> handleBusinessException(BusinessException e) {
        log.warn("业务异常: code={}, message={}", e.getCode(), e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理未登录异常
     */
    @ExceptionHandler(NotLoginException.class)
    public Result<String> handleNotLoginException(NotLoginException e) {
        log.warn("认证异常（不应发生，已移除认证）: type={}", e.getType());
        return Result.error(ResponseCodeEnum.SYSTEM_ERROR.getCode(), "系统错误：不应触发认证异常");
    }

    /**
     * 处理权限不足异常
     */
    @ExceptionHandler(NotPermissionException.class)
    public Result<String> handleNotPermissionException(NotPermissionException e) {
        log.warn("权限不足: {}", e.getMessage());
        return Result.error(ResponseCodeEnum.PERMISSION_DENIED.getCode(), 
                           ResponseCodeEnum.PERMISSION_DENIED.getMsg() + "：" + e.getPermission());
    }

    /**
     * 处理角色不足异常
     */
    @ExceptionHandler(NotRoleException.class)
    public Result<String> handleNotRoleException(NotRoleException e) {
        log.warn("角色不足: {}", e.getMessage());
        return Result.error(ResponseCodeEnum.PERMISSION_DENIED.getCode(), 
                           ResponseCodeEnum.ROLE_NOT_FOUND.getMsg() + "：" + e.getRole());
    }

    /**
     * 处理非法参数异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public Result<String> handleIllegalArgumentException(IllegalArgumentException e) {
        log.warn("参数异常: {}", e.getMessage());
        return Result.error(ResponseCodeEnum.PARAM_ERROR.getCode(), 
                           ResponseCodeEnum.PARAM_ERROR.getMsg() + "：" + e.getMessage());
    }

    /**
     * 处理运行时异常
     */
    @ExceptionHandler(RuntimeException.class)
    public Result<String> handleRuntimeException(RuntimeException e) {
        log.error("运行时异常", e);
        return Result.error(ResponseCodeEnum.SYSTEM_ERROR.getCode(), 
                           ResponseCodeEnum.SYSTEM_ERROR.getMsg());
    }

    /**
     * 处理其他异常
     */
    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {
        log.error("未知异常", e);
        return Result.error(ResponseCodeEnum.SYSTEM_ERROR.getCode(), 
                           ResponseCodeEnum.SYSTEM_ERROR.getMsg());
    }
}

