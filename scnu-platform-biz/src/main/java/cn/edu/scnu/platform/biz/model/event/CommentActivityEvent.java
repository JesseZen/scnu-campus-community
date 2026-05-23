package cn.edu.scnu.platform.biz.model.event;

/**
 * 评论活动事件。
 *
 * @author Jesse Zen
 */
public class CommentActivityEvent {

    private Long actorUserId;
    private Long postId;
    private Long commentId;
    private CommentActivityTypeEnum activityType;
    private Long replyToUserId;
    private String replyToName;

    public Long getActorUserId() {
        return actorUserId;
    }

    public void setActorUserId(Long actorUserId) {
        this.actorUserId = actorUserId;
    }

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    public Long getCommentId() {
        return commentId;
    }

    public void setCommentId(Long commentId) {
        this.commentId = commentId;
    }

    public CommentActivityTypeEnum getActivityType() {
        return activityType;
    }

    public void setActivityType(CommentActivityTypeEnum activityType) {
        this.activityType = activityType;
    }

    public Long getReplyToUserId() {
        return replyToUserId;
    }

    public void setReplyToUserId(Long replyToUserId) {
        this.replyToUserId = replyToUserId;
    }

    public String getReplyToName() {
        return replyToName;
    }

    public void setReplyToName(String replyToName) {
        this.replyToName = replyToName;
    }

    @Override
    public String toString() {
        return "CommentActivityEvent{"
                + "actorUserId=" + actorUserId
                + ", postId=" + postId
                + ", commentId=" + commentId
                + ", activityType=" + activityType
                + ", replyToUserId=" + replyToUserId
                + ", replyToName='" + replyToName + '\''
                + '}';
    }
}
