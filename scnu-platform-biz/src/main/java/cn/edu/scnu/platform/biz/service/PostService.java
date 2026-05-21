package cn.edu.scnu.platform.biz.service;

import cn.edu.scnu.platform.biz.model.dto.PostCreateDTO;
import cn.edu.scnu.platform.biz.model.vo.PostPageVO;
import cn.edu.scnu.platform.biz.model.vo.PostVO;

/**
 * 帖子服务。
 *
 * @author Jesse Zen
 */
public interface PostService {

    /**
     * 发布帖子。
     *
     * @param postCreateDTO 发布请求
     * @return 帖子
     */
    PostVO create(PostCreateDTO postCreateDTO);

    /**
     * 查询帖子列表。
     *
     * @param page 页码
     * @param pageSize 每页数量
     * @param userId 作者主键
     * @return 帖子分页
     */
    PostPageVO list(Integer page, Integer pageSize, Long userId);

    /**
     * 按分类查询帖子列表。
     *
     * @param category 分类
     * @param page 页码
     * @param pageSize 每页数量
     * @return 帖子分页
     */
    PostPageVO listByCategory(String category, Integer page, Integer pageSize);

    /**
     * 查询帖子详情。
     *
     * @param id 帖子主键
     * @return 帖子
     */
    PostVO detail(Long id);

    /**
     * 搜索帖子。
     *
     * @param keyword 关键词
     * @param category 分类
     * @param page 页码
     * @param pageSize 每页数量
     * @return 帖子分页
     */
    PostPageVO search(String keyword, String category, Integer page, Integer pageSize);

    /**
     * 更新置顶状态。
     *
     * @param id 帖子主键
     * @param top 置顶状态
     * @return 帖子
     */
    PostVO updateTop(Long id, Boolean top);

    /**
     * 更新精华状态。
     *
     * @param id 帖子主键
     * @param essence 精华状态
     * @return 帖子
     */
    PostVO updateEssence(Long id, Boolean essence);

    /**
     * 删除帖子。
     *
     * @param id 帖子主键
     */
    void delete(Long id);
}
