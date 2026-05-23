package cn.edu.scnu.platform.biz.convert;

import cn.edu.scnu.platform.biz.model.dataobject.CommentImageDO;
import cn.edu.scnu.platform.biz.model.dataobject.PostCommentDO;
import cn.edu.scnu.platform.biz.model.vo.CommentVO;
import cn.edu.scnu.platform.common.constant.CommentConstants;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 评论模型转换器。
 *
 * @author Jesse Zen
 */
@Component
public class CommentConvert {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern(CommentConstants.DATETIME_PATTERN);

    public CommentVO toCommentVO(PostCommentDO postCommentDO, List<CommentImageDO> commentImages) {
        if (postCommentDO == null) {
            return null;
        }
        CommentVO commentVO = new CommentVO();
        commentVO.setId(postCommentDO.getId() == null ? null : String.valueOf(postCommentDO.getId()));
        commentVO.setPostId(postCommentDO.getPostId() == null ? null : String.valueOf(postCommentDO.getPostId()));
        commentVO.setContent(postCommentDO.getContent());
        commentVO.setImages(commentImages.stream().map(CommentImageDO::getImageUrl).toList());
        commentVO.setAuthorId(postCommentDO.getAuthorId() == null ? null : String.valueOf(postCommentDO.getAuthorId()));
        if (Boolean.TRUE.equals(postCommentDO.getAnonymous())) {
            commentVO.setAuthorName(postCommentDO.getAnonymousName());
            commentVO.setAuthorAvatar(postCommentDO.getAnonymousAvatar());
        } else {
            commentVO.setAuthorName(postCommentDO.getAuthorName());
            commentVO.setAuthorAvatar(postCommentDO.getAuthorAvatar());
        }
        commentVO.setAnonymous(postCommentDO.getAnonymous());
        commentVO.setAnonymousName(postCommentDO.getAnonymousName());
        commentVO.setAnonymousAvatar(postCommentDO.getAnonymousAvatar());
        commentVO.setParentId(postCommentDO.getParentId() == null ? null : String.valueOf(postCommentDO.getParentId()));
        commentVO.setReplyToId(postCommentDO.getReplyToUserId() == null
                ? null
                : String.valueOf(postCommentDO.getReplyToUserId()));
        commentVO.setReplyToName(postCommentDO.getReplyToName());
        commentVO.setCreateTime(postCommentDO.getCreateTime() == null
                ? null
                : postCommentDO.getCreateTime().format(DATE_TIME_FORMATTER));
        return commentVO;
    }
}
