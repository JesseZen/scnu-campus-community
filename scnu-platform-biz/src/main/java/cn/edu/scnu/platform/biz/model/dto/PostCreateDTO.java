package cn.edu.scnu.platform.biz.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * 帖子发布 DTO。
 *
 * @author Jesse Zen
 */
public class PostCreateDTO {

    @NotBlank
    @Size(min = 5, max = 31)
    private String title;
    @NotBlank
    @Size(min = 5, max = 2000)
    private String content;
    @NotBlank
    private String category;
    @NotNull
    private Boolean anonymous;
    private List<String> images;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Boolean getAnonymous() {
        return anonymous;
    }

    public void setAnonymous(Boolean anonymous) {
        this.anonymous = anonymous;
    }

    public List<String> getImages() {
        return images;
    }

    public void setImages(List<String> images) {
        this.images = images;
    }

    @Override
    public String toString() {
        return "PostCreateDTO{"
                + "title='" + title + '\''
                + ", content='" + content + '\''
                + ", category='" + category + '\''
                + ", anonymous=" + anonymous
                + ", images=" + images
                + '}';
    }
}
