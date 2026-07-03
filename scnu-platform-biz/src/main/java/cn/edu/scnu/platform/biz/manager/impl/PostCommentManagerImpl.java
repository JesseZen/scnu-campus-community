package cn.edu.scnu.platform.biz.manager.impl;

import cn.edu.scnu.platform.biz.dao.CommentImageDao;
import cn.edu.scnu.platform.biz.dao.PostCommentDao;
import cn.edu.scnu.platform.biz.dao.PostDao;
import cn.edu.scnu.platform.biz.dao.UserAccountDao;
import cn.edu.scnu.platform.biz.manager.CommentActivityPublisher;
import cn.edu.scnu.platform.biz.manager.PostCommentManager;
import cn.edu.scnu.platform.biz.model.dataobject.CommentImageDO;
import cn.edu.scnu.platform.biz.model.dataobject.PostCommentDO;
import cn.edu.scnu.platform.biz.model.dataobject.PostDO;
import cn.edu.scnu.platform.biz.model.dataobject.UserAccountDO;
import cn.edu.scnu.platform.biz.model.dto.CommentCreateDTO;
import cn.edu.scnu.platform.biz.model.event.CommentActivityEvent;
import cn.edu.scnu.platform.biz.model.event.CommentActivityTypeEnum;
import cn.edu.scnu.platform.biz.model.enums.CommentStatusEnum;
import cn.edu.scnu.platform.biz.model.query.CommentQuery;
import cn.edu.scnu.platform.common.constant.CommentConstants;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 评论域管理器实现。
 *
 * @author Jesse Zen
 */
@Component
public class PostCommentManagerImpl implements PostCommentManager {

    private final PostCommentDao postCommentDao;
    private final CommentImageDao commentImageDao;
    private final PostDao postDao;
    private final UserAccountDao userAccountDao;
    private final CommentActivityPublisher commentActivityPublisher;

    public PostCommentManagerImpl(PostCommentDao postCommentDao, CommentImageDao commentImageDao, PostDao postDao,
            UserAccountDao userAccountDao, CommentActivityPublisher commentActivityPublisher) {
        this.postCommentDao = postCommentDao;
        this.commentImageDao = commentImageDao;
        this.postDao = postDao;
        this.userAccountDao = userAccountDao;
        this.commentActivityPublisher = commentActivityPublisher;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PostCommentDO create(PostDO postDO, UserAccountDO author, CommentCreateDTO commentCreateDTO,
            List<String> imageUrls, Long uploaderId) {
        return doCreate(postDO, author, null, commentCreateDTO, imageUrls, uploaderId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PostCommentDO reply(PostDO postDO, UserAccountDO author, PostCommentDO targetComment,
            CommentCreateDTO commentCreateDTO, List<String> imageUrls, Long uploaderId) {
        return doCreate(postDO, author, targetComment, commentCreateDTO, imageUrls, uploaderId);
    }

    @Override
    public PostCommentDO findActiveById(Long id) {
        return postCommentDao.findActiveById(id);
    }

    @Override
    public List<PostCommentDO> list(CommentQuery commentQuery) {
        return postCommentDao.list(commentQuery);
    }

    @Override
    public List<PostCommentDO> listActiveByPostId(Long postId) {
        return postCommentDao.listActiveByPostId(postId);
    }

    @Override
    public Long count(CommentQuery commentQuery) {
        return postCommentDao.count(commentQuery);
    }

    @Override
    public List<String> listImageUrls(Long commentId) {
        return commentImageDao.listByCommentId(commentId).stream().map(CommentImageDO::getImageUrl).toList();
    }

    @Override
    public List<CommentImageDO> listImages(Long commentId) {
        return commentImageDao.listByCommentId(commentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(PostCommentDO postCommentDO) {
        LocalDateTime now = LocalDateTime.now();
        List<PostCommentDO> allActiveComments = postCommentDao.listActiveByPostId(postCommentDO.getPostId());
        List<PostCommentDO> commentsToDelete = collectCommentsToDelete(postCommentDO, allActiveComments);
        for (PostCommentDO commentToDelete : commentsToDelete) {
            commentImageDao.deleteByCommentIds(List.of(commentToDelete.getId()));
            postCommentDao.updateStatus(commentToDelete.getId(), CommentStatusEnum.DELETED.getCode(), now);
            postDao.decreaseCommentCount(commentToDelete.getPostId(), now);
            userAccountDao.decreaseCommentCount(commentToDelete.getAuthorId(), now);
        }
    }

    private PostCommentDO doCreate(PostDO postDO, UserAccountDO author, PostCommentDO targetComment,
            CommentCreateDTO commentCreateDTO, List<String> imageUrls, Long uploaderId) {
        LocalDateTime now = LocalDateTime.now();
        PostCommentDO postCommentDO = buildComment(postDO, author, targetComment, commentCreateDTO, now);
        postCommentDao.insert(postCommentDO);
        insertImages(postCommentDO.getId(), imageUrls, uploaderId, now);
        postDao.increaseCommentCount(postDO.getId(), now);
        userAccountDao.increaseCommentCount(author.getId(), now);
        commentActivityPublisher.publish(buildEvent(postCommentDO, postDO, targetComment));
        return postCommentDO;
    }

    private PostCommentDO buildComment(PostDO postDO, UserAccountDO author, PostCommentDO targetComment,
            CommentCreateDTO commentCreateDTO, LocalDateTime now) {
        PostCommentDO postCommentDO = new PostCommentDO();
        postCommentDO.setPostId(postDO.getId());
        postCommentDO.setParentId(targetComment == null ? CommentConstants.ROOT_PARENT_ID : targetComment.getId());
        postCommentDO.setReplyToUserId(targetComment == null ? null : targetComment.getAuthorId());
        postCommentDO.setReplyToName(targetComment == null ? null : resolveDisplayName(targetComment));
        postCommentDO.setContent(commentCreateDTO.getContent());
        postCommentDO.setAuthorId(author.getId());
        postCommentDO.setAuthorName(author.getName());
        postCommentDO.setAuthorAvatar(author.getAvatar());
        postCommentDO.setAnonymous(commentCreateDTO.getAnonymous());
        postCommentDO.setAnonymousName(CommentConstants.ANONYMOUS_NAME);
        postCommentDO.setAnonymousAvatar(CommentConstants.ANONYMOUS_AVATAR);
        postCommentDO.setStatus(CommentStatusEnum.ACTIVE.getCode());
        postCommentDO.setCreateTime(now);
        postCommentDO.setUpdateTime(now);
        return postCommentDO;
    }

    private void insertImages(Long commentId, List<String> imageUrls, Long uploaderId, LocalDateTime now) {
        if (imageUrls == null) {
            return;
        }
        for (int index = 0; index < imageUrls.size(); index++) {
            CommentImageDO commentImageDO = new CommentImageDO();
            commentImageDO.setCommentId(commentId);
            commentImageDO.setUploaderId(uploaderId);
            commentImageDO.setImageUrl(imageUrls.get(index));
            commentImageDO.setSortOrder(index);
            commentImageDO.setCreateTime(now);
            commentImageDao.insert(commentImageDO);
        }
    }

    private CommentActivityEvent buildEvent(PostCommentDO postCommentDO, PostDO postDO, PostCommentDO targetComment) {
        CommentActivityEvent commentActivityEvent = new CommentActivityEvent();
        commentActivityEvent.setActorUserId(postCommentDO.getAuthorId());
        commentActivityEvent.setPostId(postDO.getId());
        commentActivityEvent.setCommentId(postCommentDO.getId());
        commentActivityEvent.setActivityType(targetComment == null
                ? CommentActivityTypeEnum.COMMENT
                : CommentActivityTypeEnum.REPLY);
        commentActivityEvent.setReplyToUserId(targetComment == null ? null : targetComment.getAuthorId());
        commentActivityEvent.setReplyToName(targetComment == null ? null : resolveDisplayName(targetComment));
        return commentActivityEvent;
    }

    private String resolveDisplayName(PostCommentDO postCommentDO) {
        if (Boolean.TRUE.equals(postCommentDO.getAnonymous())) {
            return postCommentDO.getAnonymousName();
        }
        return postCommentDO.getAuthorName();
    }

    private List<PostCommentDO> collectCommentsToDelete(PostCommentDO rootComment, List<PostCommentDO> allActiveComments) {
        Map<Long, List<PostCommentDO>> childrenByParentId = new LinkedHashMap<>();
        for (PostCommentDO comment : allActiveComments) {
            childrenByParentId.computeIfAbsent(comment.getParentId(), key -> new ArrayList<>()).add(comment);
        }

        List<PostCommentDO> commentsToDelete = new ArrayList<>();
        ArrayDeque<PostCommentDO> queue = new ArrayDeque<>();
        queue.add(rootComment);
        while (!queue.isEmpty()) {
            PostCommentDO current = queue.removeFirst();
            commentsToDelete.add(current);
            for (PostCommentDO child : childrenByParentId.getOrDefault(current.getId(), List.of())) {
                queue.addLast(child);
            }
        }
        return commentsToDelete;
    }
}
