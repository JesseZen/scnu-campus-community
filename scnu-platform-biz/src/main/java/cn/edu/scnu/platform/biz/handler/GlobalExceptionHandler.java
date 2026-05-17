package cn.edu.scnu.platform.biz.handler;

import cn.edu.scnu.platform.common.api.ApiResponse;
import cn.edu.scnu.platform.common.api.ResultCode;
import cn.edu.scnu.platform.common.exception.AuthException;
import cn.edu.scnu.platform.common.exception.BusinessException;
import cn.edu.scnu.platform.common.exception.SystemException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.servlet.resource.NoResourceFoundException;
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
    public ResponseEntity<ApiResponse<Void>> handleBusinessException(BusinessException exception) {
        return ResponseEntity.status(exception.getHttpStatus())
                .body(ApiResponse.failure(exception.getResultCode(), null, exception.getErrorMessage()));
    }

    @ExceptionHandler(AuthException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthException(AuthException exception) {
        return ResponseEntity.status(exception.getHttpStatus())
                .body(ApiResponse.failure(exception.getResultCode(), null, exception.getErrorMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException exception) {
        FieldError fieldError = exception.getBindingResult().getFieldError();
        String errorMessage = fieldError == null ? ResultCode.PARAM_INVALID.getErrorMessage()
                : fieldError.getField() + ":" + fieldError.getDefaultMessage();
        return ResponseEntity.status(ResultCode.PARAM_INVALID.getHttpStatus())
                .body(ApiResponse.failure(ResultCode.PARAM_INVALID, null, errorMessage));
    }

    @ExceptionHandler(SystemException.class)
    public ResponseEntity<ApiResponse<Void>> handleSystemException(SystemException exception) {
        return ResponseEntity.status(ResultCode.INTERNAL_ERROR.getHttpStatus())
                .body(ApiResponse.failure(ResultCode.INTERNAL_ERROR, null, ResultCode.INTERNAL_ERROR.getErrorMessage()));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNoResourceFoundException(NoResourceFoundException exception) {
        return ResponseEntity.status(ResultCode.NOT_FOUND.getHttpStatus())
                .body(ApiResponse.failure(ResultCode.NOT_FOUND, null, exception.getMessage()));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse<Void>> handleMaxUploadSizeExceededException(
            MaxUploadSizeExceededException exception) {
        return ResponseEntity.status(ResultCode.FILE_SIZE_EXCEEDED.getHttpStatus())
                .body(ApiResponse.failure(ResultCode.FILE_SIZE_EXCEEDED, null, ResultCode.FILE_SIZE_EXCEEDED.getErrorMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleException(Exception exception) {
        return ResponseEntity.status(ResultCode.INTERNAL_ERROR.getHttpStatus())
                .body(ApiResponse.failure(ResultCode.INTERNAL_ERROR, null, ResultCode.INTERNAL_ERROR.getErrorMessage()));
    }
}
