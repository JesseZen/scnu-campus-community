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

    PostVO create(PostCreateDTO postCreateDTO);

    PostPageVO list(Integer page, Integer pageSize, Long userId);

    PostPageVO listByCategory(String category, Integer page, Integer pageSize);

    PostVO detail(Long id);

    PostPageVO search(String keyword, String category, Integer page, Integer pageSize);

    PostVO updateTop(Long id, Boolean top);

    PostVO updateEssence(Long id, Boolean essence);

    void delete(Long id);
}
