package cn.edu.scnu.platform.biz.model.dto;

/**
 * 评论创建 DTO。
 *
 * @author Jesse Zen
 */
public class CommentCreateDTO {

    private String content;
    private Boolean anonymous;

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Boolean getAnonymous() {
        return anonymous;
    }

    public void setAnonymous(Boolean anonymous) {
        this.anonymous = anonymous;
    }

    @Override
    public String toString() {
        return "CommentCreateDTO{"
                + "content='" + content + '\''
                + ", anonymous=" + anonymous
                + '}';
    }
}
