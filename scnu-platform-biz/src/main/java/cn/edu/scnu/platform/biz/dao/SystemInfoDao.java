package cn.edu.scnu.platform.biz.dao;

import cn.edu.scnu.platform.biz.model.dataobject.SystemInfoDO;

/**
 * 系统信息数据访问接口。
 *
 * @author Jesse Zen
 */
public interface SystemInfoDao {

    /**
     * 查询系统基础信息。
     *
     * @return 系统基础信息
     */
    SystemInfoDO findSystemInfo();
}
