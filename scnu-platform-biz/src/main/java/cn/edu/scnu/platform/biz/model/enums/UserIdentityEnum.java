package cn.edu.scnu.platform.biz.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 用户身份枚举。
 *
 * @author Jesse Zen
 */
public enum UserIdentityEnum {

    /**
     * 学生身份。
     */
    STUDENT("student"),
    /**
     * 教师身份。
     */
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
