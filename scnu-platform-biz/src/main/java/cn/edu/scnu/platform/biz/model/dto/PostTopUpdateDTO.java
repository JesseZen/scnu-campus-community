package cn.edu.scnu.platform.biz.model.dto;

import jakarta.validation.constraints.NotNull;

/**
 * 帖子置顶状态更新 DTO。
 *
 * @author Jesse Zen
 */
public class PostTopUpdateDTO {

    @NotNull
    private Boolean top;

    public Boolean getTop() {
        return top;
    }

    public void setTop(Boolean top) {
        this.top = top;
    }

    @Override
    public String toString() {
        return "PostTopUpdateDTO{"
                + "top=" + top
                + '}';
    }
}
