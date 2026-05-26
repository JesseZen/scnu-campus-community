package cn.edu.scnu.platform.biz.model.dataobject;

import java.time.LocalDateTime;

/**
 * 用户通知 DO。
 *
 * @author Jesse Zen
 */
public class UserNotificationDO {

    private Long id;
    private Long recipientUserId;
    private Long actorUserId;
    private String type;
    private String title;
    private String content;
    private Long postId;
    private Boolean read;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getRecipientUserId() {
        return recipientUserId;
    }

    public void setRecipientUserId(Long recipientUserId) {
        this.recipientUserId = recipientUserId;
    }

    public Long getActorUserId() {
        return actorUserId;
    }

    public void setActorUserId(Long actorUserId) {
        this.actorUserId = actorUserId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    public Boolean getRead() {
        return read;
    }

    public void setRead(Boolean read) {
        this.read = read;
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
        return "UserNotificationDO{"
                + "id=" + id
                + ", recipientUserId=" + recipientUserId
                + ", actorUserId=" + actorUserId
                + ", type='" + type + '\''
                + ", title='" + title + '\''
                + ", content='" + content + '\''
                + ", postId=" + postId
                + ", read=" + read
                + ", createTime=" + createTime
                + ", updateTime=" + updateTime
                + '}';
    }
}
