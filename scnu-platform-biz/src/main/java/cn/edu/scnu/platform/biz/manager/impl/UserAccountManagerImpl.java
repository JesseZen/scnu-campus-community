package cn.edu.scnu.platform.biz.manager.impl;

import cn.edu.scnu.platform.biz.dao.UserAccountDao;
import cn.edu.scnu.platform.biz.manager.UserAccountManager;
import cn.edu.scnu.platform.biz.model.dataobject.UserAccountDO;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 用户账号域管理器实现。
 *
 * @author Jesse Zen
 */
@Component
public class UserAccountManagerImpl implements UserAccountManager {

    private final UserAccountDao userAccountDao;

    public UserAccountManagerImpl(UserAccountDao userAccountDao) {
        this.userAccountDao = userAccountDao;
    }

    @Override
    public UserAccountDO findByStudentId(String studentId) {
        return userAccountDao.findByStudentId(studentId);
    }

    @Override
    public UserAccountDO findById(Long id) {
        return userAccountDao.findById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserAccountDO create(UserAccountDO userAccountDO) {
        userAccountDao.insert(userAccountDO);
        return userAccountDO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void increaseCommentCount(Long id) {
        userAccountDao.increaseCommentCount(id, LocalDateTime.now());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void decreaseCommentCount(Long id) {
        userAccountDao.decreaseCommentCount(id, LocalDateTime.now());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(Long id, String name, String phone, String avatar) {
        userAccountDao.updateProfile(id, name, phone, avatar, LocalDateTime.now());
    }
}
