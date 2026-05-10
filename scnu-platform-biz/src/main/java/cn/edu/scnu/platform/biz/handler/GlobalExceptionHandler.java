package cn.edu.scnu.platform.biz.handler;

import cn.edu.scnu.platform.common.api.ApiResponse;
import cn.edu.scnu.platform.common.api.ResultCode;
import cn.edu.scnu.platform.common.exception.BusinessException;
import cn.edu.scnu.platform.common.exception.SystemException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器。
 *
 * @author Jesse Zen
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ApiResponse<Void> handleBusinessException(BusinessException exception) {
        return ApiResponse.failure(ResultCode.BAD_REQUEST, null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiResponse<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException exception) {
        return ApiResponse.failure(ResultCode.BAD_REQUEST, null);
    }

    @ExceptionHandler(SystemException.class)
    public ApiResponse<Void> handleSystemException(SystemException exception) {
        return ApiResponse.failure(ResultCode.INTERNAL_ERROR, null);
    }

    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleException(Exception exception) {
        return ApiResponse.failure(ResultCode.INTERNAL_ERROR, null);
    }
}
