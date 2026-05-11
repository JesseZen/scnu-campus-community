package cn.edu.scnu.platform.biz.manager.impl;

import cn.edu.scnu.platform.biz.dao.UserAccountDao;
import cn.edu.scnu.platform.biz.manager.UserAccountManager;
import cn.edu.scnu.platform.biz.model.dataobject.UserAccountDO;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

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
}
