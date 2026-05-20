package cn.edu.scnu.platform.biz.manager.impl;

import cn.edu.scnu.platform.biz.dao.PostDao;
import cn.edu.scnu.platform.biz.dao.PostImageDao;
import cn.edu.scnu.platform.biz.dao.UserAccountDao;
import cn.edu.scnu.platform.biz.manager.PostManager;
import cn.edu.scnu.platform.biz.model.dataobject.PostDO;
import cn.edu.scnu.platform.biz.model.dataobject.PostImageDO;
import cn.edu.scnu.platform.biz.model.enums.PostStatusEnum;
import cn.edu.scnu.platform.biz.model.query.PostQuery;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 帖子域管理器实现。
 *
 * @author Jesse Zen
 */
@Component
public class PostManagerImpl implements PostManager {

    private final PostDao postDao;
    private final PostImageDao postImageDao;
    private final UserAccountDao userAccountDao;

    public PostManagerImpl(PostDao postDao, PostImageDao postImageDao, UserAccountDao userAccountDao) {
        this.postDao = postDao;
        this.postImageDao = postImageDao;
        this.userAccountDao = userAccountDao;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PostDO create(PostDO postDO, List<String> images) {
        postDao.insert(postDO);
        LocalDateTime now = postDO.getCreateTime();
        for (int i = 0; i < images.size(); i++) {
            PostImageDO postImageDO = new PostImageDO();
            postImageDO.setPostId(postDO.getId());
            postImageDO.setImageUrl(images.get(i));
            postImageDO.setSortOrder(i);
            postImageDO.setCreateTime(now);
            postImageDao.insert(postImageDO);
        }
        userAccountDao.increasePostCount(postDO.getAuthorId(), LocalDateTime.now());
        return postDO;
    }

    @Override
    public PostDO findActiveById(Long id) {
        return postDao.findActiveById(id);
    }

    @Override
    public List<PostDO> list(PostQuery postQuery) {
        return postDao.list(postQuery);
    }

    @Override
    public Long count(PostQuery postQuery) {
        return postDao.count(postQuery);
    }

    @Override
    public List<String> listImageUrls(Long postId) {
        return postImageDao.listByPostId(postId).stream().map(PostImageDO::getImageUrl).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PostDO updateTop(PostDO postDO, Boolean top) {
        postDao.updateTop(postDO.getId(), top, LocalDateTime.now());
        return postDao.findActiveById(postDO.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PostDO updateEssence(PostDO postDO, Boolean essence) {
        postDao.updateEssence(postDO.getId(), essence, LocalDateTime.now());
        return postDao.findActiveById(postDO.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(PostDO postDO) {
        postDao.updateStatus(postDO.getId(), PostStatusEnum.DELETED.getCode(), LocalDateTime.now());
        userAccountDao.decreasePostCount(postDO.getAuthorId(), LocalDateTime.now());
    }
}
