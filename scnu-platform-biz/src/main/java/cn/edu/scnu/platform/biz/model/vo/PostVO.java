package cn.edu.scnu.platform.biz.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * 帖子 VO。
 *
 * @author Jesse Zen
 */
public class PostVO {

    private String id;
    private String title;
    private String content;
    private String category;
    private List<String> images;
    private String authorId;
    private String authorName;
    private String authorAvatar;
    private Long commentCount;
    private Boolean top;
    private Boolean essence;
    private Boolean anonymous;
    private String anonymousName;
    private String anonymousAvatar;
    private String createTime;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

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

    public List<String> getImages() {
        return images;
    }

    public void setImages(List<String> images) {
        this.images = images;
    }

    public String getAuthorId() {
        return authorId;
    }

    public void setAuthorId(String authorId) {
        this.authorId = authorId;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getAuthorAvatar() {
        return authorAvatar;
    }

    public void setAuthorAvatar(String authorAvatar) {
        this.authorAvatar = authorAvatar;
    }

    public Long getCommentCount() {
        return commentCount;
    }

    public void setCommentCount(Long commentCount) {
        this.commentCount = commentCount;
    }

    @JsonProperty("isTop")
    public Boolean getTop() {
        return top;
    }

    public void setTop(Boolean top) {
        this.top = top;
    }

    @JsonProperty("isEssence")
    public Boolean getEssence() {
        return essence;
    }

    public void setEssence(Boolean essence) {
        this.essence = essence;
    }

    public Boolean getAnonymous() {
        return anonymous;
    }

    public void setAnonymous(Boolean anonymous) {
        this.anonymous = anonymous;
    }

    public String getAnonymousName() {
        return anonymousName;
    }

    public void setAnonymousName(String anonymousName) {
        this.anonymousName = anonymousName;
    }

    public String getAnonymousAvatar() {
        return anonymousAvatar;
    }

    public void setAnonymousAvatar(String anonymousAvatar) {
        this.anonymousAvatar = anonymousAvatar;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "PostVO{"
                + "id='" + id + '\''
                + ", title='" + title + '\''
                + ", content='" + content + '\''
                + ", category='" + category + '\''
                + ", images=" + images
                + ", authorId='" + authorId + '\''
                + ", authorName='" + authorName + '\''
                + ", authorAvatar='" + authorAvatar + '\''
                + ", commentCount=" + commentCount
                + ", top=" + top
                + ", essence=" + essence
                + ", anonymous=" + anonymous
                + ", anonymousName='" + anonymousName + '\''
                + ", anonymousAvatar='" + anonymousAvatar + '\''
                + ", createTime='" + createTime + '\''
                + '}';
    }
}
