package cn.edu.scnu.platform.biz.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 评论状态枚举。
 *
 * @author Jesse Zen
 */
public enum CommentStatusEnum {

    /**
     * 正常状态。
     */
    ACTIVE("active"),
    /**
     * 已删除状态。
     */
    DELETED("deleted");

    private final String code;

    CommentStatusEnum(String code) {
        this.code = code;
    }

    @JsonValue
    public String getCode() {
        return code;
    }
}
