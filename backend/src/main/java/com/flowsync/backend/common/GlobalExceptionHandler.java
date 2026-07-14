package com.flowsync.backend.common;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 文件功能：统一把业务校验、数据库约束和未知异常转换成 ApiResponse。
 * 文件联系：Service 抛出异常后由本类拦截；前端 request.js 读取 success/message；
 * 这样项目、任务、用户和总结模块都遵循需求书规定的统一返回结构。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 参数或业务规则不满足时返回 400。 */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(IllegalArgumentException exception) {
        log.warn("业务请求校验失败: {}", exception.getMessage());
        return ResponseEntity.badRequest().body(ApiResponse.failure(exception.getMessage()));
    }

    /** JSON 格式、日期格式等请求体解析失败时返回明确的参数错误，而不是 500。 */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnreadableRequest(HttpMessageNotReadableException exception) {
        log.warn("请求体解析失败: {}", exception.getMostSpecificCause().getMessage());
        return ResponseEntity.badRequest().body(ApiResponse.failure("请求参数格式错误，请检查日期和字段类型"));
    }

    /** 外键、唯一键等数据库约束冲突时返回 409。 */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataIntegrityException(DataIntegrityViolationException exception) {
        log.error("数据库约束冲突", exception);
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiResponse.failure("当前数据存在关联记录，无法完成该操作"));
    }

    /** 未预期错误只返回安全提示，不暴露 SQL 和服务器堆栈。 */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpectedException(Exception exception) {
        // 前端不暴露 SQL/堆栈，但后端必须记录完整原因，否则只能看到笼统的 500 提示。
        log.error("接口处理失败", exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.failure("服务器处理失败，请稍后重试"));
    }
}
