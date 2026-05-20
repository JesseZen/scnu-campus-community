package cn.edu.scnu.platform.biz.manager;

import cn.edu.scnu.platform.biz.model.dataobject.PostDO;
import cn.edu.scnu.platform.biz.model.query.PostQuery;

import java.util.List;

/**
 * 帖子域管理器。
 *
 * @author Jesse Zen
 */
public interface PostManager {

    /**
     * 创建帖子和图片。
     *
     * @param postDO 帖子
     * @param images 图片 URL
     * @return 创建后的帖子
     */
    PostDO create(PostDO postDO, List<String> images);

    /**
     * 查询正常帖子。
     *
     * @param id 主键
     * @return 帖子
     */
    PostDO findActiveById(Long id);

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
     * 查询图片 URL。
     *
     * @param postId 帖子主键
     * @return 图片 URL
     */
    List<String> listImageUrls(Long postId);

    /**
     * 更新置顶状态。
     *
     * @param postDO 帖子
     * @param top 置顶状态
     * @return 更新后的帖子
     */
    PostDO updateTop(PostDO postDO, Boolean top);

    /**
     * 更新精华状态。
     *
     * @param postDO 帖子
     * @param essence 精华状态
     * @return 更新后的帖子
     */
    PostDO updateEssence(PostDO postDO, Boolean essence);

    /**
     * 逻辑删除帖子。
     *
     * @param postDO 帖子
     */
    void delete(PostDO postDO);
}
