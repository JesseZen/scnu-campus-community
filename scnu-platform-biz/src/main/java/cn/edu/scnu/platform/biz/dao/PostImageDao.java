package cn.edu.scnu.platform.biz.dao;

import cn.edu.scnu.platform.biz.model.dataobject.PostImageDO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 帖子图片数据访问接口。
 *
 * @author Jesse Zen
 */
public interface PostImageDao {

    /**
     * 新增帖子图片。
     *
     * @param postImageDO 帖子图片
     * @return 影响行数
     */
    int insert(PostImageDO postImageDO);

    /**
     * 按帖子主键查询图片。
     *
     * @param postId 帖子主键
     * @return 图片列表
     */
    List<PostImageDO> listByPostId(@Param("postId") Long postId);
}
