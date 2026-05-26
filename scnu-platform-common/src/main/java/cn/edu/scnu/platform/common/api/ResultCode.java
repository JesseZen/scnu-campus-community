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
    SUCCESS(200, "00000", "操作成功", "操作成功", "操作成功"),
    /**
     * 请求参数错误。
     */
    BAD_REQUEST(400, "A0400", "请求参数错误", "请求参数错误", "请求参数错误"),
    /**
     * 请求参数格式错误。
     */
    PARAM_INVALID(400, "A0421", "请求参数错误", "请求参数格式不正确", "请求参数格式不正确"),
    /**
     * 未完成身份认证。
     */
    UNAUTHORIZED(401, "A0301", "未授权", "请先登录", "缺少有效登录态"),
    /**
     * 账号不存在。
     */
    ACCOUNT_NOT_FOUND(401, "A0201", "登录失败", "账号不存在", "未找到匹配账号"),
    /**
     * 密码错误。
     */
    PASSWORD_INCORRECT(401, "A0210", "登录失败", "账号或密码错误", "账号密码校验失败"),
    /**
     * Token 已过期。
     */
    TOKEN_EXPIRED(401, "A0230", "登录已过期", "登录已过期，请重新登录", "登录态已过期"),
    /**
     * 账号重复。
     */
    DUPLICATE_ACCOUNT(400, "A0111", "注册失败", "学号或工号已存在", "账号唯一键冲突"),
    /**
     * 手机号格式错误。
     */
    PHONE_FORMAT_INVALID(400, "A0151", "请求参数错误", "手机号格式不正确", "手机号格式校验失败"),
    /**
     * 上传文件类型不支持。
     */
    FILE_TYPE_UNSUPPORTED(400, "A0701", "上传失败", "文件类型不支持", "上传文件类型不匹配"),
    /**
     * 上传文件体积超过限制。
     */
    FILE_SIZE_EXCEEDED(400, "A0702", "上传失败", "文件大小超过限制", "上传文件太大"),
    /**
     * 当前用户无权限访问。
     */
    FORBIDDEN(403, "A0303", "无权限访问", "无权限访问", "当前账号无权限访问资源"),
    /**
     * 请求资源不存在。
     */
    NOT_FOUND(404, "A0404", "请求资源不存在", "请求资源不存在", "目标资源不存在"),
    /**
     * 上传存储失败。
     */
    UPLOAD_STORAGE_FAILED(500, "B0710", "上传失败", "文件上传失败，请稍后再试", "文件存储或元数据持久化失败"),
    /**
     * 帖子不存在。
     */
    POST_NOT_FOUND(404, "A0405", "帖子不存在", "帖子不存在或已删除", "帖子不存在或已逻辑删除"),
    /**
     * 帖子操作无权限。
     */
    POST_FORBIDDEN(403, "A0304", "无权限操作帖子", "无权限操作该帖子", "当前账号无帖子操作权限"),
    /**
     * 帖子内容不合法。
     */
    POST_CONTENT_ILLEGAL(400, "A0422", "帖子内容不合法", "帖子内容包含不支持发布的信息", "帖子标题或正文命中敏感内容规则"),
    /**
     * 帖子图片数量超过限制。
     */
    POST_IMAGE_COUNT_EXCEEDED(400, "A0423", "请求参数错误", "帖子图片最多上传9张", "帖子图片数量超过限制"),
    /**
     * 评论不存在。
     */
    COMMENT_NOT_FOUND(404, "A0406", "评论不存在", "评论不存在或已删除", "评论不存在或已逻辑删除"),
    /**
     * 评论操作无权限。
     */
    COMMENT_FORBIDDEN(403, "A0305", "无权限操作评论", "无权限操作该评论", "当前账号无评论操作权限"),
    /**
     * 评论内容不合法。
     */
    COMMENT_CONTENT_ILLEGAL(400, "A0424", "评论内容不合法", "评论内容包含不支持发布的信息", "评论正文命中敏感内容规则"),
    /**
     * 评论图片数量超过限制。
     */
    COMMENT_IMAGE_COUNT_EXCEEDED(400, "A0425", "请求参数错误", "评论图片最多上传3张", "评论图片数量超过限制"),
    /**
     * 通知不存在。
     */
    NOTIFICATION_NOT_FOUND(404, "A0407", "通知不存在", "通知不存在或已删除", "通知不存在"),
    /**
     * 通知操作无权限。
     */
    NOTIFICATION_FORBIDDEN(403, "A0306", "无权限操作通知", "无权限操作该通知", "当前账号无通知操作权限"),
    /**
     * 系统内部异常。
     */
    INTERNAL_ERROR(500, "B0001", "服务器内部错误", "系统繁忙，请稍后再试", "系统内部异常");

    private final int httpStatus;
    private final String errorCode;
    private final String message;
    private final String userTip;
    private final String errorMessage;

    ResultCode(int httpStatus, String errorCode, String message, String userTip, String errorMessage) {
        this.httpStatus = httpStatus;
        this.errorCode = errorCode;
        this.message = message;
        this.userTip = userTip;
        this.errorMessage = errorMessage;
    }

    public int getCode() {
        return httpStatus;
    }

    public int getHttpStatus() {
        return httpStatus;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getMessage() {
        return message;
    }

    public String getUserTip() {
        return userTip;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
