package cn.edu.scnu.platform.biz.model.vo;

import java.util.List;

/**
 * 评论 VO。
 *
 * @author Jesse Zen
 */
public class CommentVO {

    private String id;
    private String postId;
    private String content;
    private List<String> images;
    private String authorId;
    private String authorName;
    private String authorAvatar;
    private Boolean anonymous;
    private String anonymousName;
    private String anonymousAvatar;
    private String parentId;
    private String replyToId;
    private String replyToName;
    private String createTime;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPostId() {
        return postId;
    }

    public void setPostId(String postId) {
        this.postId = postId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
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

    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }

    public String getReplyToId() {
        return replyToId;
    }

    public void setReplyToId(String replyToId) {
        this.replyToId = replyToId;
    }

    public String getReplyToName() {
        return replyToName;
    }

    public void setReplyToName(String replyToName) {
        this.replyToName = replyToName;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "CommentVO{"
                + "id='" + id + '\''
                + ", postId='" + postId + '\''
                + ", content='" + content + '\''
                + ", images=" + images
                + ", authorId='" + authorId + '\''
                + ", authorName='" + authorName + '\''
                + ", authorAvatar='" + authorAvatar + '\''
                + ", anonymous=" + anonymous
                + ", anonymousName='" + anonymousName + '\''
                + ", anonymousAvatar='" + anonymousAvatar + '\''
                + ", parentId='" + parentId + '\''
                + ", replyToId='" + replyToId + '\''
                + ", replyToName='" + replyToName + '\''
                + ", createTime='" + createTime + '\''
                + '}';
    }
}
