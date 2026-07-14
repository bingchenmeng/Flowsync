package com.flowsync.backend.common;

/**
 * 文件功能：统一封装 FlowSync 所有业务接口的返回结果。
 *
 * 业务联系：
 * - Controller 使用 success 或 failure 返回统一结构；
 * - 前端 Axios 只需要读取 response.data.success、message 和 data；
 * - 统一结构对应需求说明书 2.2、7.3，避免不同模块返回数组、对象、空响应等多种格式；
 * - GlobalExceptionHandler 负责把异常转换为同样可识别的失败响应。
 */
public class ApiResponse<T> {

    private boolean success;
    private String message;
    private T data;

    public ApiResponse() {
    }

    public ApiResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    /** 业务成功且携带数据。 */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, "操作成功", data);
    }

    /** 业务成功但没有需要返回的业务数据。 */
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    /** 业务失败；data 固定为空，便于前端统一提示。 */
    public static <T> ApiResponse<T> failure(String message) {
        return new ApiResponse<>(false, message, null);
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
}
