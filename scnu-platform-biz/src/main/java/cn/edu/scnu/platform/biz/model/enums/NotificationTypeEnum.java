package cn.edu.scnu.platform.biz.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 通知类型枚举。
 *
 * @author Jesse Zen
 */
public enum NotificationTypeEnum {

    /**
     * 评论通知。
     */
    COMMENT("comment"),
    /**
     * 回复通知。
     */
    REPLY("reply"),
    /**
     * 系统通知。
     */
    SYSTEM("system");

    private final String code;

    NotificationTypeEnum(String code) {
        this.code = code;
    }

    @JsonValue
    public String getCode() {
        return code;
    }
}
