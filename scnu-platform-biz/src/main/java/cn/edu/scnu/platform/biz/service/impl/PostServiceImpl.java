package cn.edu.scnu.platform.biz.service.impl;

import cn.edu.scnu.platform.biz.convert.PostConvert;
import cn.edu.scnu.platform.biz.manager.PostCommentManager;
import cn.edu.scnu.platform.biz.manager.PostManager;
import cn.edu.scnu.platform.biz.manager.UserAccountManager;
import cn.edu.scnu.platform.biz.model.dataobject.PostCommentDO;
import cn.edu.scnu.platform.biz.model.dataobject.PostDO;
import cn.edu.scnu.platform.biz.model.dataobject.PostImageDO;
import cn.edu.scnu.platform.biz.model.dataobject.UserAccountDO;
import cn.edu.scnu.platform.biz.model.dto.CurrentUserInfoDTO;
import cn.edu.scnu.platform.biz.model.dto.PostCreateDTO;
import cn.edu.scnu.platform.biz.model.enums.PostCategoryEnum;
import cn.edu.scnu.platform.biz.model.enums.PostStatusEnum;
import cn.edu.scnu.platform.biz.model.enums.UploadTypeEnum;
import cn.edu.scnu.platform.biz.model.enums.UserIdentityEnum;
import cn.edu.scnu.platform.biz.model.query.PostQuery;
import cn.edu.scnu.platform.biz.model.vo.PostPageVO;
import cn.edu.scnu.platform.biz.model.vo.PostVO;
import cn.edu.scnu.platform.biz.service.PostService;
import cn.edu.scnu.platform.biz.service.UploadService;
import cn.edu.scnu.platform.biz.support.AvatarUrlBuilder;
import cn.edu.scnu.platform.biz.support.AuthContextHolder;
import cn.edu.scnu.platform.common.api.ResultCode;
import cn.edu.scnu.platform.common.constant.PostConstants;
import cn.edu.scnu.platform.common.exception.AuthException;
import cn.edu.scnu.platform.common.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 帖子服务实现。
 *
 * @author Jesse Zen
 */
@Service
public class PostServiceImpl implements PostService {

    private static final String SENSITIVE_WORD = "违规";

    private final PostManager postManager;
    private final UserAccountManager userAccountManager;
    private final PostCommentManager postCommentManager;
    private final PostConvert postConvert;
    private final UploadService uploadService;
    private final AvatarUrlBuilder avatarUrlBuilder;

    public PostServiceImpl(PostManager postManager, UserAccountManager userAccountManager,
            PostCommentManager postCommentManager, PostConvert postConvert,
            UploadService uploadService, AvatarUrlBuilder avatarUrlBuilder) {
        this.postManager = postManager;
        this.userAccountManager = userAccountManager;
        this.postCommentManager = postCommentManager;
        this.postConvert = postConvert;
        this.uploadService = uploadService;
        this.avatarUrlBuilder = avatarUrlBuilder;
    }

    @Override
    public PostVO create(PostCreateDTO postCreateDTO) {
        validateCreate(postCreateDTO);
        CurrentUserInfoDTO currentUserInfoDTO = requireCurrentUser();
        UserAccountDO author = userAccountManager.findById(currentUserInfoDTO.getId());
        if (author == null) {
            throw new AuthException(ResultCode.ACCOUNT_NOT_FOUND);
        }
        LocalDateTime now = LocalDateTime.now();
        PostDO postDO = new PostDO();
        postDO.setTitle(postCreateDTO.getTitle().trim());
        postDO.setContent(postCreateDTO.getContent().trim());
        postDO.setCategory(postCreateDTO.getCategory());
        postDO.setAuthorId(author.getId());
        postDO.setAuthorName(author.getName());
        postDO.setAuthorAvatar(avatarUrlBuilder.resolveUserAvatar(author));
        postDO.setAnonymous(postCreateDTO.getAnonymous());
        postDO.setAnonymousName(PostConstants.ANONYMOUS_NAME);
        postDO.setAnonymousAvatar(PostConstants.ANONYMOUS_AVATAR);
        postDO.setTop(Boolean.FALSE);
        postDO.setEssence(Boolean.FALSE);
        postDO.setStatus(PostStatusEnum.ACTIVE.getCode());
        postDO.setCommentCount(0L);
        postDO.setCreateTime(now);
        postDO.setUpdateTime(now);
        List<String> images = normalizeImages(postCreateDTO.getImages());
        PostDO created = postManager.create(postDO, images);
        List<PostImageDO> imageDataObjects = images.stream().map(imageUrl -> {
            PostImageDO postImageDO = new PostImageDO();
            postImageDO.setImageUrl(imageUrl);
            return postImageDO;
        }).toList();
        return postConvert.toPostVO(created, imageDataObjects);
    }

    @Override
    public PostVO create(String title, String content, String category, Boolean anonymous, List<MultipartFile> images) {
        List<MultipartFile> normalizedImages = normalizeMultipartImages(images);
        CurrentUserInfoDTO currentUserInfoDTO = requireCurrentUser();
        List<String> imageUrls = uploadService.storeImages(currentUserInfoDTO, UploadTypeEnum.POST, normalizedImages);
        PostCreateDTO postCreateDTO = new PostCreateDTO();
        postCreateDTO.setTitle(title);
        postCreateDTO.setContent(content);
        postCreateDTO.setCategory(category);
        postCreateDTO.setAnonymous(Boolean.TRUE.equals(anonymous));
        postCreateDTO.setImages(imageUrls);
        try {
            return create(postCreateDTO);
        } catch (RuntimeException exception) {
            uploadService.cleanupStoredImages(imageUrls);
            throw exception;
        }
    }

    @Override
    public PostPageVO list(Integer page, Integer pageSize, Long userId) {
        PostQuery postQuery = buildPageQuery(page, pageSize);
        postQuery.setAuthorId(userId);
        return toPageVO(postQuery);
    }

    @Override
    public PostPageVO listByCategory(String category, Integer page, Integer pageSize) {
        validateCategory(category);
        PostQuery postQuery = buildPageQuery(page, pageSize);
        postQuery.setCategory(category);
        return toPageVO(postQuery);
    }

    @Override
    public PostVO detail(Long id) {
        return toPostVO(requireActivePost(id));
    }

    @Override
    public PostPageVO search(String keyword, String category, Integer page, Integer pageSize) {
        PostQuery postQuery = buildPageQuery(page, pageSize);
        if (StringUtils.hasText(category)) {
            validateCategory(category);
            postQuery.setCategory(category);
        }
        if (StringUtils.hasText(keyword)) {
            postQuery.setKeyword(keyword.trim());
        }
        return toPageVO(postQuery);
    }

    @Override
    public PostVO updateTop(Long id, Boolean top) {
        requireModerator();
        PostDO postDO = requireActivePost(id);
        return toPostVO(postManager.updateTop(postDO, top));
    }

    @Override
    public PostVO updateEssence(Long id, Boolean essence) {
        requireModerator();
        PostDO postDO = requireActivePost(id);
        return toPostVO(postManager.updateEssence(postDO, essence));
    }

    @Override
    public void delete(Long id) {
        CurrentUserInfoDTO currentUserInfoDTO = requireCurrentUser();
        PostDO postDO = requireActivePost(id);
        if (!postDO.getAuthorId().equals(currentUserInfoDTO.getId()) && !isModerator(currentUserInfoDTO)) {
            throw new BusinessException(ResultCode.POST_FORBIDDEN);
        }
        List<PostCommentDO> activeComments = postCommentManager.listActiveByPostId(id);
        for (PostCommentDO comment : activeComments) {
            postCommentManager.delete(comment);
        }
        postManager.delete(postDO);
    }

    private void validateCreate(PostCreateDTO postCreateDTO) {
        validateCategory(postCreateDTO.getCategory());
        String title = postCreateDTO.getTitle();
        if (title == null || title.trim().isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_INVALID, "title:标题不能为空");
        }
        String trimmedTitle = title.trim();
        if (trimmedTitle.length() < 5 || trimmedTitle.length() > 31) {
            throw new BusinessException(ResultCode.PARAM_INVALID, "title:标题长度需在5-31个字之间");
        }
        String content = postCreateDTO.getContent();
        if (content == null || content.trim().isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_INVALID, "content:正文不能为空");
        }
        String trimmedContent = content.trim();
        if (trimmedContent.length() < 5 || trimmedContent.length() > 2000) {
            throw new BusinessException(ResultCode.PARAM_INVALID, "content:正文长度需在5-2000个字之间");
        }
        List<String> images = normalizeImages(postCreateDTO.getImages());
        if (images.size() > PostConstants.MAX_IMAGE_COUNT) {
            throw new BusinessException(ResultCode.POST_IMAGE_COUNT_EXCEEDED);
        }
        if (containsSensitiveWord(trimmedTitle) || containsSensitiveWord(trimmedContent)) {
            throw new BusinessException(ResultCode.POST_CONTENT_ILLEGAL);
        }
    }

    private boolean containsSensitiveWord(String content) {
        return content != null && content.contains(SENSITIVE_WORD);
    }

    private void validateCategory(String category) {
        if (!PostCategoryEnum.contains(category)) {
            throw new BusinessException(ResultCode.PARAM_INVALID, "category:unsupported category");
        }
    }

    private List<String> normalizeImages(List<String> images) {
        if (images == null) {
            return List.of();
        }
        List<String> normalized = new ArrayList<>();
        for (String image : images) {
            if (StringUtils.hasText(image)) {
                normalized.add(image.trim());
            }
        }
        return normalized;
    }

    private List<MultipartFile> normalizeMultipartImages(List<MultipartFile> images) {
        if (images == null) {
            return List.of();
        }
        List<MultipartFile> normalized = new ArrayList<>();
        for (MultipartFile image : images) {
            if (image != null && !image.isEmpty()) {
                normalized.add(image);
            }
        }
        if (normalized.size() > PostConstants.MAX_IMAGE_COUNT) {
            throw new BusinessException(ResultCode.POST_IMAGE_COUNT_EXCEEDED);
        }
        return normalized;
    }

    private PostQuery buildPageQuery(Integer page, Integer pageSize) {
        int safePage = page == null || page < 1 ? PostConstants.DEFAULT_PAGE : page;
        int safePageSize = pageSize == null || pageSize < 1 ? PostConstants.DEFAULT_PAGE_SIZE : pageSize;
        safePageSize = Math.min(safePageSize, PostConstants.MAX_PAGE_SIZE);
        PostQuery postQuery = new PostQuery();
        postQuery.setPage(safePage);
        postQuery.setPageSize(safePageSize);
        postQuery.setOffset((safePage - 1) * safePageSize);
        postQuery.setStatus(PostStatusEnum.ACTIVE.getCode());
        return postQuery;
    }

    private PostPageVO toPageVO(PostQuery postQuery) {
        List<PostVO> records = postManager.list(postQuery).stream().map(this::toPostVO).toList();
        PostPageVO postPageVO = new PostPageVO();
        postPageVO.setRecords(records);
        postPageVO.setTotal(postManager.count(postQuery));
        postPageVO.setPage(postQuery.getPage());
        postPageVO.setPageSize(postQuery.getPageSize());
        return postPageVO;
    }

    private PostVO toPostVO(PostDO postDO) {
        List<PostImageDO> images = postManager.listImageUrls(postDO.getId()).stream().map(imageUrl -> {
            PostImageDO postImageDO = new PostImageDO();
            postImageDO.setImageUrl(imageUrl);
            return postImageDO;
        }).toList();
        return postConvert.toPostVO(postDO, images);
    }

    private PostDO requireActivePost(Long id) {
        PostDO postDO = postManager.findActiveById(id);
        if (postDO == null) {
            throw new BusinessException(ResultCode.POST_NOT_FOUND);
        }
        return postDO;
    }

    private CurrentUserInfoDTO requireCurrentUser() {
        CurrentUserInfoDTO currentUserInfoDTO = AuthContextHolder.getCurrentUser();
        if (currentUserInfoDTO == null || currentUserInfoDTO.getId() == null) {
            throw new AuthException(ResultCode.UNAUTHORIZED);
        }
        return currentUserInfoDTO;
    }

    private void requireModerator() {
        if (!isModerator(requireCurrentUser())) {
            throw new BusinessException(ResultCode.POST_FORBIDDEN);
        }
    }

    private boolean isModerator(CurrentUserInfoDTO currentUserInfoDTO) {
        return UserIdentityEnum.TEACHER.getCode().equals(currentUserInfoDTO.getIdentity());
    }
}
