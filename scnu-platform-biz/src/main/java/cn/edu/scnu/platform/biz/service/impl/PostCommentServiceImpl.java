package cn.edu.scnu.platform.biz.service.impl;

import cn.edu.scnu.platform.biz.convert.CommentConvert;
import cn.edu.scnu.platform.biz.manager.PostCommentManager;
import cn.edu.scnu.platform.biz.manager.PostManager;
import cn.edu.scnu.platform.biz.manager.UserAccountManager;
import cn.edu.scnu.platform.biz.model.dataobject.CommentImageDO;
import cn.edu.scnu.platform.biz.model.dataobject.PostCommentDO;
import cn.edu.scnu.platform.biz.model.dataobject.PostDO;
import cn.edu.scnu.platform.biz.model.dataobject.UserAccountDO;
import cn.edu.scnu.platform.biz.model.dto.CommentCreateDTO;
import cn.edu.scnu.platform.biz.model.dto.CurrentUserInfoDTO;
import cn.edu.scnu.platform.biz.model.enums.CommentStatusEnum;
import cn.edu.scnu.platform.biz.model.enums.UploadTypeEnum;
import cn.edu.scnu.platform.biz.model.enums.UserIdentityEnum;
import cn.edu.scnu.platform.biz.model.query.CommentQuery;
import cn.edu.scnu.platform.biz.model.vo.CommentPageVO;
import cn.edu.scnu.platform.biz.model.vo.CommentVO;
import cn.edu.scnu.platform.biz.service.PostCommentService;
import cn.edu.scnu.platform.biz.service.UploadService;
import cn.edu.scnu.platform.biz.support.AvatarUrlBuilder;
import cn.edu.scnu.platform.biz.support.AuthContextHolder;
import cn.edu.scnu.platform.common.api.ResultCode;
import cn.edu.scnu.platform.common.constant.CommentConstants;
import cn.edu.scnu.platform.common.exception.AuthException;
import cn.edu.scnu.platform.common.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 评论服务实现。
 *
 * @author Jesse Zen
 */
@Service
public class PostCommentServiceImpl implements PostCommentService {

    private static final String SENSITIVE_WORD = "违规";

    private final PostCommentManager postCommentManager;
    private final PostManager postManager;
    private final UserAccountManager userAccountManager;
    private final UploadService uploadService;
    private final CommentConvert commentConvert;
    private final AvatarUrlBuilder avatarUrlBuilder;

    public PostCommentServiceImpl(PostCommentManager postCommentManager, PostManager postManager,
            UserAccountManager userAccountManager, UploadService uploadService, CommentConvert commentConvert,
            AvatarUrlBuilder avatarUrlBuilder) {
        this.postCommentManager = postCommentManager;
        this.postManager = postManager;
        this.userAccountManager = userAccountManager;
        this.uploadService = uploadService;
        this.commentConvert = commentConvert;
        this.avatarUrlBuilder = avatarUrlBuilder;
    }

    @Override
    public CommentVO create(Long postId, String content, Boolean anonymous, List<MultipartFile> images) {
        PostDO postDO = requireActivePost(postId);
        CurrentUserInfoDTO currentUserInfoDTO = requireCurrentUser();
        UserAccountDO author = requireCurrentUserAccount(currentUserInfoDTO.getId());
        author.setAvatar(avatarUrlBuilder.resolveUserAvatar(author));
        CommentCreateDTO commentCreateDTO = buildCreateDTO(content, anonymous);
        List<String> imageUrls = storeImages(currentUserInfoDTO, normalizeFiles(images));
        try {
            PostCommentDO created = postCommentManager.create(postDO, author, commentCreateDTO, imageUrls,
                    currentUserInfoDTO.getId());
            return toCommentVO(created);
        } catch (RuntimeException exception) {
            uploadService.cleanupStoredImages(imageUrls);
            throw exception;
        }
    }

    @Override
    public CommentVO reply(Long postId, Long commentId, String content, Boolean anonymous, List<MultipartFile> images) {
        PostDO postDO = requireActivePost(postId);
        CurrentUserInfoDTO currentUserInfoDTO = requireCurrentUser();
        UserAccountDO author = requireCurrentUserAccount(currentUserInfoDTO.getId());
        author.setAvatar(avatarUrlBuilder.resolveUserAvatar(author));
        PostCommentDO targetComment = requireReplyTarget(postId, commentId);
        CommentCreateDTO commentCreateDTO = buildCreateDTO(content, anonymous);
        List<String> imageUrls = storeImages(currentUserInfoDTO, normalizeFiles(images));
        try {
            PostCommentDO created = postCommentManager.reply(postDO, author, targetComment, commentCreateDTO, imageUrls,
                    currentUserInfoDTO.getId());
            return toCommentVO(created);
        } catch (RuntimeException exception) {
            uploadService.cleanupStoredImages(imageUrls);
            throw exception;
        }
    }

    @Override
    public CommentPageVO list(Long postId, Integer page, Integer pageSize) {
        requireActivePost(postId);
        CommentQuery commentQuery = buildPageQuery(postId, page, pageSize);
        List<CommentVO> records = postCommentManager.list(commentQuery).stream().map(this::toCommentVO).toList();
        CommentPageVO commentPageVO = new CommentPageVO();
        commentPageVO.setRecords(records);
        commentPageVO.setTotal(postCommentManager.count(commentQuery));
        commentPageVO.setPage(commentQuery.getPage());
        commentPageVO.setPageSize(commentQuery.getPageSize());
        return commentPageVO;
    }

    @Override
    public void delete(Long postId, Long commentId) {
        PostDO postDO = requireActivePost(postId);
        PostCommentDO postCommentDO = requireReplyTarget(postDO.getId(), commentId);
        CurrentUserInfoDTO currentUserInfoDTO = requireCurrentUser();
        if (!postCommentDO.getAuthorId().equals(currentUserInfoDTO.getId()) && !isModerator(currentUserInfoDTO)) {
            throw new BusinessException(ResultCode.COMMENT_FORBIDDEN);
        }
        uploadService.cleanupStoredImages(collectCommentImageUrls(postDO.getId(), commentId));
        postCommentManager.delete(postCommentDO);
    }

    private CommentCreateDTO buildCreateDTO(String content, Boolean anonymous) {
        String normalizedContent = content == null ? null : content.trim();
        if (!StringUtils.hasText(normalizedContent)
                || normalizedContent.length() > CommentConstants.MAX_CONTENT_LENGTH
                || containsSensitiveWord(normalizedContent)) {
            throw new BusinessException(ResultCode.COMMENT_CONTENT_ILLEGAL);
        }
        CommentCreateDTO commentCreateDTO = new CommentCreateDTO();
        commentCreateDTO.setContent(normalizedContent);
        commentCreateDTO.setAnonymous(Boolean.TRUE.equals(anonymous));
        return commentCreateDTO;
    }

    private boolean containsSensitiveWord(String content) {
        return content != null && content.contains(SENSITIVE_WORD);
    }

    private List<MultipartFile> normalizeFiles(List<MultipartFile> images) {
        if (images == null) {
            return List.of();
        }
        List<MultipartFile> normalized = new ArrayList<>();
        for (MultipartFile image : images) {
            if (image != null && !image.isEmpty()) {
                normalized.add(image);
            }
        }
        if (normalized.size() > CommentConstants.MAX_IMAGE_COUNT) {
            throw new BusinessException(ResultCode.COMMENT_IMAGE_COUNT_EXCEEDED);
        }
        return normalized;
    }

    private List<String> storeImages(CurrentUserInfoDTO currentUserInfoDTO, List<MultipartFile> images) {
        return uploadService.storeImages(currentUserInfoDTO, UploadTypeEnum.COMMENT, images);
    }

    private CommentQuery buildPageQuery(Long postId, Integer page, Integer pageSize) {
        int safePage = page == null || page < 1 ? CommentConstants.DEFAULT_PAGE : page;
        int safePageSize = pageSize == null || pageSize < 1 ? CommentConstants.DEFAULT_PAGE_SIZE : pageSize;
        safePageSize = Math.min(safePageSize, CommentConstants.MAX_PAGE_SIZE);
        CommentQuery commentQuery = new CommentQuery();
        commentQuery.setPostId(postId);
        commentQuery.setPage(safePage);
        commentQuery.setPageSize(safePageSize);
        commentQuery.setOffset((safePage - 1) * safePageSize);
        commentQuery.setStatus(CommentStatusEnum.ACTIVE.getCode());
        return commentQuery;
    }

    private CommentVO toCommentVO(PostCommentDO postCommentDO) {
        return commentConvert.toCommentVO(postCommentDO, postCommentManager.listImages(postCommentDO.getId()));
    }

    private PostDO requireActivePost(Long postId) {
        PostDO postDO = postManager.findActiveById(postId);
        if (postDO == null) {
            throw new BusinessException(ResultCode.POST_NOT_FOUND);
        }
        return postDO;
    }

    private PostCommentDO requireReplyTarget(Long postId, Long commentId) {
        PostCommentDO postCommentDO = postCommentManager.findActiveById(commentId);
        if (postCommentDO == null || !postId.equals(postCommentDO.getPostId())) {
            throw new BusinessException(ResultCode.COMMENT_NOT_FOUND);
        }
        return postCommentDO;
    }

    private CurrentUserInfoDTO requireCurrentUser() {
        CurrentUserInfoDTO currentUserInfoDTO = AuthContextHolder.getCurrentUser();
        if (currentUserInfoDTO == null || currentUserInfoDTO.getId() == null) {
            throw new AuthException(ResultCode.UNAUTHORIZED);
        }
        return currentUserInfoDTO;
    }

    private UserAccountDO requireCurrentUserAccount(Long userId) {
        UserAccountDO userAccountDO = userAccountManager.findById(userId);
        if (userAccountDO == null) {
            throw new AuthException(ResultCode.ACCOUNT_NOT_FOUND);
        }
        return userAccountDO;
    }

    private boolean isModerator(CurrentUserInfoDTO currentUserInfoDTO) {
        return UserIdentityEnum.TEACHER.getCode().equals(currentUserInfoDTO.getIdentity());
    }

    private List<String> collectCommentImageUrls(Long postId, Long rootCommentId) {
        List<PostCommentDO> allComments = postCommentManager.listActiveByPostId(postId);
        Map<Long, PostCommentDO> commentsById = new HashMap<>(allComments.size());
        for (PostCommentDO comment : allComments) {
            commentsById.put(comment.getId(), comment);
        }
        Set<Long> commentIdsToDelete = new LinkedHashSet<>();
        commentIdsToDelete.add(rootCommentId);
        for (PostCommentDO comment : allComments) {
            if (isDescendantOf(comment, rootCommentId, commentsById)) {
                commentIdsToDelete.add(comment.getId());
            }
        }
        List<String> imageUrls = new ArrayList<>();
        for (Long commentId : commentIdsToDelete) {
            imageUrls.addAll(postCommentManager.listImageUrls(commentId));
        }
        return imageUrls;
    }

    private boolean isDescendantOf(PostCommentDO comment, Long rootCommentId, Map<Long, PostCommentDO> commentsById) {
        Long parentId = comment.getParentId();
        while (parentId != null && parentId > 0) {
            if (parentId.equals(rootCommentId)) {
                return true;
            }
            PostCommentDO parent = commentsById.get(parentId);
            if (parent == null) {
                return false;
            }
            parentId = parent.getParentId();
        }
        return false;
    }
}
