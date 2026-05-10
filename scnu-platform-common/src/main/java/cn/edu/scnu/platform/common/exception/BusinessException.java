package cn.edu.scnu.platform.common.exception;

import cn.edu.scnu.platform.common.api.ResultCode;

/**
 * 业务异常定义。
 *
 * @author Jesse Zen
 */
public class BusinessException extends RuntimeException {

    private final ResultCode resultCode;
    private final String errorMessage;

    public BusinessException(ResultCode resultCode) {
        this(resultCode, resultCode.getErrorMessage());
    }

    public BusinessException(ResultCode resultCode, String errorMessage) {
        super(errorMessage);
        this.resultCode = resultCode;
        this.errorMessage = errorMessage;
    }

    public int getCode() {
        return resultCode.getCode();
    }

    public int getHttpStatus() {
        return resultCode.getHttpStatus();
    }

    public String getErrorCode() {
        return resultCode.getErrorCode();
    }

    public String getUserTip() {
        return resultCode.getUserTip();
    }

    public ResultCode getResultCode() {
        return resultCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
