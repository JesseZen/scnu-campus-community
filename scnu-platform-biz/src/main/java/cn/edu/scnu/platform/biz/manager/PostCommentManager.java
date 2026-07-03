package cn.edu.scnu.platform.biz.manager;

import cn.edu.scnu.platform.biz.model.dataobject.PostCommentDO;
import cn.edu.scnu.platform.biz.model.dataobject.PostDO;
import cn.edu.scnu.platform.biz.model.dataobject.UserAccountDO;
import cn.edu.scnu.platform.biz.model.dataobject.CommentImageDO;
import cn.edu.scnu.platform.biz.model.dto.CommentCreateDTO;
import cn.edu.scnu.platform.biz.model.query.CommentQuery;

import java.util.List;

/**
 * 评论域管理器。
 *
 * @author Jesse Zen
 */
public interface PostCommentManager {

    /**
     * 创建评论。
     *
     * @param postDO 帖子
     * @param author 作者
     * @param commentCreateDTO 评论请求
     * @param imageUrls 图片地址
     * @param uploaderId 上传人主键
     * @return 评论
     */
    PostCommentDO create(PostDO postDO, UserAccountDO author, CommentCreateDTO commentCreateDTO,
            List<String> imageUrls, Long uploaderId);

    /**
     * 创建回复。
     *
     * @param postDO 帖子
     * @param author 作者
     * @param targetComment 目标评论
     * @param commentCreateDTO 回复请求
     * @param imageUrls 图片地址
     * @param uploaderId 上传人主键
     * @return 评论
     */
    PostCommentDO reply(PostDO postDO, UserAccountDO author, PostCommentDO targetComment,
            CommentCreateDTO commentCreateDTO, List<String> imageUrls, Long uploaderId);

    /**
     * 查询正常评论。
     *
     * @param id 主键
     * @return 评论
     */
    PostCommentDO findActiveById(Long id);

    /**
     * 查询评论列表。
     *
     * @param commentQuery 查询条件
     * @return 评论列表
     */
    List<PostCommentDO> list(CommentQuery commentQuery);

    /**
     * 查询帖子下全部正常评论。
     *
     * @param postId 帖子主键
     * @return 评论列表
     */
    List<PostCommentDO> listActiveByPostId(Long postId);

    /**
     * 统计评论数量。
     *
     * @param commentQuery 查询条件
     * @return 评论数量
     */
    Long count(CommentQuery commentQuery);

    /**
     * 查询图片 URL。
     *
     * @param commentId 评论主键
     * @return 图片 URL
     */
    List<String> listImageUrls(Long commentId);

    /**
     * 查询评论图片。
     *
     * @param commentId 评论主键
     * @return 图片列表
     */
    List<CommentImageDO> listImages(Long commentId);

    /**
     * 逻辑删除评论。
     *
     * @param postCommentDO 评论
     */
    void delete(PostCommentDO postCommentDO);
}
