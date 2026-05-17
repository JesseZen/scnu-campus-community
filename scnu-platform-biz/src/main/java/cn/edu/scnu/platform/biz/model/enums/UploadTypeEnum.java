package cn.edu.scnu.platform.biz.model.enums;

/**
 * 上传类型枚举。
 *
 * @author Jesse Zen
 */
public enum UploadTypeEnum {

    /**
     * 帖子图片。
     */
    POST("post"),
    /**
     * 评论图片。
     */
    COMMENT("comment"),
    /**
     * 头像图片。
     */
    AVATAR("avatar");

    private final String code;

    UploadTypeEnum(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static UploadTypeEnum fromCode(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        for (UploadTypeEnum uploadTypeEnum : values()) {
            if (uploadTypeEnum.code.equalsIgnoreCase(code)) {
                return uploadTypeEnum;
            }
        }
        return null;
    }
}
