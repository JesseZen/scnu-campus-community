package cn.edu.scnu.platform.biz.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 用户身份枚举。
 *
 * @author Jesse Zen
 */
public enum UserIdentityEnum {

    STUDENT("student"),
    TEACHER("teacher");

    private final String code;

    UserIdentityEnum(String code) {
        this.code = code;
    }

    @JsonValue
    public String getCode() {
        return code;
    }
}
