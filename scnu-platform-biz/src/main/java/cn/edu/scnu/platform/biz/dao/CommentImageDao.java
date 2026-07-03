package cn.edu.scnu.platform.biz.dao;

import cn.edu.scnu.platform.biz.model.dataobject.CommentImageDO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 评论图片数据访问接口。
 *
 * @author Jesse Zen
 */
public interface CommentImageDao {

    /**
     * 新增评论图片。
     *
     * @param commentImageDO 评论图片
     * @return 影响行数
     */
    int insert(CommentImageDO commentImageDO);

    /**
     * 按评论主键查询图片列表。
     *
     * @param commentId 评论主键
     * @return 图片列表
     */
    List<CommentImageDO> listByCommentId(@Param("commentId") Long commentId);

    /**
     * 按上传人查询评论图片。
     *
     * @param uploaderId 上传人主键
     * @return 图片列表
     */
    List<CommentImageDO> listByUploaderId(@Param("uploaderId") Long uploaderId);

    /**
     * 按评论主键批量查询图片列表。
     *
     * @param commentIds 评论主键列表
     * @return 图片列表
     */
    List<CommentImageDO> listByCommentIds(@Param("commentIds") List<Long> commentIds);

    /**
     * 按评论主键批量删除图片记录。
     *
     * @param commentIds 评论主键列表
     * @return 影响行数
     */
    int deleteByCommentIds(@Param("commentIds") List<Long> commentIds);
}
