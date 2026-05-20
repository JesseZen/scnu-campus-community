package cn.edu.scnu.platform.biz.model.dataobject;

import java.time.LocalDateTime;

/**
 * 帖子 DO。
 *
 * @author Jesse Zen
 */
public class PostDO {

    private Long id;
    private String title;
    private String content;
    private String category;
    private Long authorId;
    private String authorName;
    private String authorAvatar;
    private Boolean anonymous;
    private String anonymousName;
    private String anonymousAvatar;
    private Boolean top;
    private Boolean essence;
    private String status;
    private Long commentCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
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

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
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

    public Boolean getTop() {
        return top;
    }

    public void setTop(Boolean top) {
        this.top = top;
    }

    public Boolean getEssence() {
        return essence;
    }

    public void setEssence(Boolean essence) {
        this.essence = essence;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getCommentCount() {
        return commentCount;
    }

    public void setCommentCount(Long commentCount) {
        this.commentCount = commentCount;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public String toString() {
        return "PostDO{"
                + "id=" + id
                + ", title='" + title + '\''
                + ", content='" + content + '\''
                + ", category='" + category + '\''
                + ", authorId=" + authorId
                + ", authorName='" + authorName + '\''
                + ", authorAvatar='" + authorAvatar + '\''
                + ", anonymous=" + anonymous
                + ", anonymousName='" + anonymousName + '\''
                + ", anonymousAvatar='" + anonymousAvatar + '\''
                + ", top=" + top
                + ", essence=" + essence
                + ", status='" + status + '\''
                + ", commentCount=" + commentCount
                + ", createTime=" + createTime
                + ", updateTime=" + updateTime
                + '}';
    }
}
