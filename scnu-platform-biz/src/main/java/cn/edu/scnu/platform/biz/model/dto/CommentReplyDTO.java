package cn.edu.scnu.platform.biz.model.dto;

/**
 * 评论回复 DTO。
 *
 * @author Jesse Zen
 */
public class CommentReplyDTO extends CommentCreateDTO {

    private Long targetCommentId;

    public Long getTargetCommentId() {
        return targetCommentId;
    }

    public void setTargetCommentId(Long targetCommentId) {
        this.targetCommentId = targetCommentId;
    }

    @Override
    public String toString() {
        return "CommentReplyDTO{"
                + "targetCommentId=" + targetCommentId
                + ", super=" + super.toString()
                + '}';
    }
}
