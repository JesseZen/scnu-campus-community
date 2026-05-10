package cn.edu.scnu.platform.common.api;

/**
 * 统一返回码定义。
 *
 * @author Jesse Zen
 */
public enum ResultCode {

    /**
     * 请求成功。
     */
    SUCCESS(200, "操作成功"),
    /**
     * 请求参数错误。
     */
    BAD_REQUEST(400, "请求参数错误"),
    /**
     * 未完成身份认证。
     */
    UNAUTHORIZED(401, "未授权"),
    /**
     * 当前用户无权限访问。
     */
    FORBIDDEN(403, "无权限访问"),
    /**
     * 请求资源不存在。
     */
    NOT_FOUND(404, "请求资源不存在"),
    /**
     * 系统内部异常。
     */
    INTERNAL_ERROR(500, "服务器内部错误");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
