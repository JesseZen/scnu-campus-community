package cn.edu.scnu.platform.biz.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * 帖子分类枚举。
 *
 * @author Jesse Zen
 */
public enum PostCategoryEnum {

    /**
     * 竞赛分类。
     */
    COMPETITION("competition"),
    /**
     * 问答分类。
     */
    QA("qa"),
    /**
     * 社交分类。
     */
    SOCIAL("social");

    private final String code;

    PostCategoryEnum(String code) {
        this.code = code;
    }

    public static boolean contains(String code) {
        for (PostCategoryEnum categoryEnum : values()) {
            if (categoryEnum.code.equals(code)) {
                return true;
            }
        }
        return false;
    }

    @JsonValue
    public String getCode() {
        return code;
    }
}
