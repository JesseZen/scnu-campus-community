package cn.edu.scnu.platform.biz.dao;

import cn.edu.scnu.platform.biz.model.dataobject.PostCommentDO;
import cn.edu.scnu.platform.biz.model.query.CommentQuery;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 评论数据访问接口。
 *
 * @author Jesse Zen
 */
public interface PostCommentDao {

    /**
     * 新增评论。
     *
     * @param postCommentDO 评论
     * @return 影响行数
     */
    int insert(PostCommentDO postCommentDO);

    /**
     * 按主键查询正常评论。
     *
     * @param id 主键
     * @return 评论
     */
    PostCommentDO findActiveById(@Param("id") Long id);

    /**
     * 按主键查询评论。
     *
     * @param id 主键
     * @return 评论
     */
    PostCommentDO findById(@Param("id") Long id);

    /**
     * 查询评论列表。
     *
     * @param commentQuery 查询条件
     * @return 评论列表
     */
    List<PostCommentDO> list(CommentQuery commentQuery);

    /**
     * 查询帖子下的全部正常评论。
     *
     * @param postId 帖子主键
     * @return 评论列表
     */
    List<PostCommentDO> listActiveByPostId(@Param("postId") Long postId);

    /**
     * 统计评论总数。
     *
     * @param commentQuery 查询条件
     * @return 评论总数
     */
    Long count(CommentQuery commentQuery);

    /**
     * 更新评论状态。
     *
     * @param id 主键
     * @param status 状态
     * @param updateTime 更新时间
     * @return 影响行数
     */
    int updateStatus(@Param("id") Long id, @Param("status") String status, @Param("updateTime") LocalDateTime updateTime);
}
