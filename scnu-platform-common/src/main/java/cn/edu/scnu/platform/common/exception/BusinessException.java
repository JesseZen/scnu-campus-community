package cn.edu.scnu.platform.common.exception;

import cn.edu.scnu.platform.common.api.ResultCode;

/**
 * 业务异常定义。
 *
 * @author Jesse Zen
 */
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }

    public BusinessException(ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
    }

    public int getCode() {
        return code;
    }
}
