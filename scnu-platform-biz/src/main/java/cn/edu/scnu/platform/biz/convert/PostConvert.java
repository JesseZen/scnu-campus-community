package cn.edu.scnu.platform.biz.convert;

import cn.edu.scnu.platform.biz.model.dataobject.PostDO;
import cn.edu.scnu.platform.biz.model.dataobject.PostImageDO;
import cn.edu.scnu.platform.biz.model.vo.PostVO;
import cn.edu.scnu.platform.common.constant.PostConstants;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 帖子模型转换器。
 *
 * @author Jesse Zen
 */
@Component
public class PostConvert {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(PostConstants.DATETIME_PATTERN);

    public PostVO toPostVO(PostDO postDO, List<PostImageDO> images) {
        if (postDO == null) {
            return null;
        }
        PostVO postVO = new PostVO();
        postVO.setId(String.valueOf(postDO.getId()));
        postVO.setTitle(postDO.getTitle());
        postVO.setContent(postDO.getContent());
        postVO.setCategory(postDO.getCategory());
        postVO.setImages(images.stream().map(PostImageDO::getImageUrl).toList());
        postVO.setAuthorId(String.valueOf(postDO.getAuthorId()));
        if (Boolean.TRUE.equals(postDO.getAnonymous())) {
            postVO.setAuthorName(postDO.getAnonymousName());
            postVO.setAuthorAvatar(postDO.getAnonymousAvatar());
        } else {
            postVO.setAuthorName(postDO.getAuthorName());
            postVO.setAuthorAvatar(postDO.getAuthorAvatar());
        }
        postVO.setCommentCount(postDO.getCommentCount());
        postVO.setTop(postDO.getTop());
        postVO.setEssence(postDO.getEssence());
        postVO.setAnonymous(postDO.getAnonymous());
        postVO.setAnonymousName(postDO.getAnonymousName());
        postVO.setAnonymousAvatar(postDO.getAnonymousAvatar());
        postVO.setCreateTime(postDO.getCreateTime() == null ? null : postDO.getCreateTime().format(DATE_TIME_FORMATTER));
        return postVO;
    }
}
