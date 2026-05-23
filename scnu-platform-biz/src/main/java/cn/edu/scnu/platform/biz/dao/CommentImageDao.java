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
}
