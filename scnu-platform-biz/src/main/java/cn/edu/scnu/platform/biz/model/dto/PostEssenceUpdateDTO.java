package cn.edu.scnu.platform.biz.model.dto;

import jakarta.validation.constraints.NotNull;

/**
 * 帖子精华状态更新 DTO。
 *
 * @author Jesse Zen
 */
public class PostEssenceUpdateDTO {

    @NotNull
    private Boolean essence;

    public Boolean getEssence() {
        return essence;
    }

    public void setEssence(Boolean essence) {
        this.essence = essence;
    }

    @Override
    public String toString() {
        return "PostEssenceUpdateDTO{"
                + "essence=" + essence
                + '}';
    }
}
