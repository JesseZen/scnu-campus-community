package cn.edu.scnu.platform.biz.dao;

import cn.edu.scnu.platform.biz.model.dataobject.PostDO;
import cn.edu.scnu.platform.biz.model.query.PostQuery;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 帖子数据访问接口。
 *
 * @author Jesse Zen
 */
public interface PostDao {

    /**
     * 新增帖子。
     *
     * @param postDO 帖子
     * @return 影响行数
     */
    int insert(PostDO postDO);

    /**
     * 按主键查询正常帖子。
     *
     * @param id 主键
     * @return 帖子
     */
    PostDO findActiveById(@Param("id") Long id);

    /**
     * 按主键查询帖子。
     *
     * @param id 主键
     * @return 帖子
     */
    PostDO findById(@Param("id") Long id);

    /**
     * 查询帖子列表。
     *
     * @param postQuery 查询条件
     * @return 帖子列表
     */
    List<PostDO> list(PostQuery postQuery);

    /**
     * 统计帖子列表。
     *
     * @param postQuery 查询条件
     * @return 总数
     */
    Long count(PostQuery postQuery);

    /**
     * 增加评论数。
     *
     * @param id 主键
     * @param updateTime 更新时间
     * @return 影响行数
     */
    int increaseCommentCount(@Param("id") Long id, @Param("updateTime") LocalDateTime updateTime);

    /**
     * 减少评论数。
     *
     * @param id 主键
     * @param updateTime 更新时间
     * @return 影响行数
     */
    int decreaseCommentCount(@Param("id") Long id, @Param("updateTime") LocalDateTime updateTime);

    /**
     * 更新置顶状态。
     *
     * @param id 主键
     * @param top 置顶状态
     * @param updateTime 更新时间
     * @return 影响行数
     */
    int updateTop(@Param("id") Long id, @Param("top") Boolean top, @Param("updateTime") LocalDateTime updateTime);

    /**
     * 更新精华状态。
     *
     * @param id 主键
     * @param essence 精华状态
     * @param updateTime 更新时间
     * @return 影响行数
     */
    int updateEssence(@Param("id") Long id, @Param("essence") Boolean essence,
            @Param("updateTime") LocalDateTime updateTime);

    /**
     * 逻辑删除帖子。
     *
     * @param id 主键
     * @param status 目标状态
     * @param updateTime 更新时间
     * @return 影响行数
     */
    int updateStatus(@Param("id") Long id, @Param("status") String status, @Param("updateTime") LocalDateTime updateTime);
}
