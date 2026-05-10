package cn.edu.scnu.platform.common.api;

/**
 * 通用接口响应体。
 *
 * @author Jesse Zen
 * @param <T> 响应数据类型
 */
public class ApiResponse<T> {

    private int code;
    private String message;
    private T data;
    private Integer httpStatus;
    private String errorCode;
    private String errorMessage;
    private String userTip;

    public ApiResponse() {
    }

    public ApiResponse(int code, String message, T data, Integer httpStatus, String errorCode,
            String errorMessage, String userTip) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.httpStatus = httpStatus;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.userTip = userTip;
    }

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(ResultCode.SUCCESS.getHttpStatus(), ResultCode.SUCCESS.getMessage(), data,
                null, null, null, null);
    }

    public static <T> ApiResponse<T> failure(ResultCode resultCode, T data) {
        return failure(resultCode, data, resultCode.getErrorMessage());
    }

    public static <T> ApiResponse<T> failure(ResultCode resultCode, T data, String errorMessage) {
        return new ApiResponse<>(resultCode.getHttpStatus(), resultCode.getMessage(), data,
                resultCode.getHttpStatus(), resultCode.getErrorCode(), errorMessage, resultCode.getUserTip());
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public Integer getHttpStatus() {
        return httpStatus;
    }

    public void setHttpStatus(Integer httpStatus) {
        this.httpStatus = httpStatus;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getUserTip() {
        return userTip;
    }

    public void setUserTip(String userTip) {
        this.userTip = userTip;
    }
}
