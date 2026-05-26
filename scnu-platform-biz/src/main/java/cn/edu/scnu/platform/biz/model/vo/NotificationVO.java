package cn.edu.scnu.platform.biz.model.vo;

/**
 * 通知 VO。
 *
 * @author Jesse Zen
 */
public class NotificationVO {

    private String id;
    private String type;
    private String title;
    private String content;
    private String postId;
    private Boolean isRead;
    private String createTime;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public String getPostId() {
        return postId;
    }

    public void setPostId(String postId) {
        this.postId = postId;
    }

    public Boolean getIsRead() {
        return isRead;
    }

    public void setIsRead(Boolean isRead) {
        this.isRead = isRead;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "NotificationVO{"
                + "id='" + id + '\''
                + ", type='" + type + '\''
                + ", title='" + title + '\''
                + ", content='" + content + '\''
                + ", postId='" + postId + '\''
                + ", isRead=" + isRead
                + ", createTime='" + createTime + '\''
                + '}';
    }
}
