package cn.edu.scnu.platform.common.exception;

import cn.edu.scnu.platform.common.api.ResultCode;

/**
 * 认证鉴权异常定义。
 *
 * @author Jesse Zen
 */
public class AuthException extends BusinessException {

    public AuthException(ResultCode resultCode) {
        super(resultCode);
    }

    public AuthException(ResultCode resultCode, String errorMessage) {
        super(resultCode, errorMessage);
    }
}
