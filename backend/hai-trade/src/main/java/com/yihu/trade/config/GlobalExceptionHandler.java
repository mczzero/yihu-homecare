package com.yihu.trade.config;

import com.yihu.common.BizException;
import com.yihu.common.R;
import feign.FeignException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BizException.class)
    public R<Void> business(BizException e) {
        return R.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public R<Void> validation(Exception e) {
        String message = e instanceof MethodArgumentNotValidException ex
                ? ex.getBindingResult().getFieldErrors().stream().findFirst().map(err -> err.getDefaultMessage()).orElse("提交内容不完整")
                : ((BindException) e).getBindingResult().getFieldErrors().stream().findFirst().map(err -> err.getDefaultMessage()).orElse("提交内容不完整");
        return R.error(400, message);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public R<Void> constraint(ConstraintViolationException e) {
        return R.error(400, e.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public R<Void> unreadable(HttpMessageNotReadableException e) {
        return R.error(400, "请求格式不正确，请检查日期或数字格式");
    }

    @ExceptionHandler(FeignException.class)
    public R<Void> upstream(FeignException e) {
        log.error("Upstream service call failed: {}", e.getMessage());
        return R.error(503, "有服务暂时不可用，请确认所有后端服务均已启动后重试");
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public R<Void> duplicateKey(DuplicateKeyException e) {
        log.warn("Duplicate key request rejected: {}", e.getMessage());
        return R.error(409, "相同请求已提交，请勿重复操作");
    }

    @ExceptionHandler(Exception.class)
    public R<Void> unknown(Exception e) {
        log.error("Unexpected error", e);
        return R.error(500, "服务暂时繁忙，请稍后再试");
    }
}
