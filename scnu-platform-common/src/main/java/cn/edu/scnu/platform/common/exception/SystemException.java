package cn.edu.scnu.platform.common.exception;

import cn.edu.scnu.platform.common.api.ResultCode;

/**
 * 系统异常定义。
 *
 * @author Jesse Zen
 */
public class SystemException extends RuntimeException {

    private final int code;

    public SystemException(String message) {
        super(message);
        this.code = ResultCode.INTERNAL_ERROR.getCode();
    }

    public SystemException(String message, Throwable cause) {
        super(message, cause);
        this.code = ResultCode.INTERNAL_ERROR.getCode();
    }

    public int getCode() {
        return code;
    }
}
