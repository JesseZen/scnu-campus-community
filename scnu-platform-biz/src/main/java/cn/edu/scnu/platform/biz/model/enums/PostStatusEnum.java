package cn.edu.scnu.platform.biz.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 帖子状态枚举。
 *
 * @author Jesse Zen
 */
public enum PostStatusEnum {

    /**
     * 正常状态。
     */
    ACTIVE("active"),
    /**
     * 已删除状态。
     */
    DELETED("deleted");

    private final String code;

    PostStatusEnum(String code) {
        this.code = code;
    }

    @JsonValue
    public String getCode() {
        return code;
    }
}
