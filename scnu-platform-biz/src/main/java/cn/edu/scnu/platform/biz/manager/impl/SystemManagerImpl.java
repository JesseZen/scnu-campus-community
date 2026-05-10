package cn.edu.scnu.platform.biz.manager.impl;

import cn.edu.scnu.platform.biz.convert.SystemConvert;
import cn.edu.scnu.platform.biz.manager.SystemManager;
import cn.edu.scnu.platform.biz.model.dataobject.SystemInfoDO;
import cn.edu.scnu.platform.biz.model.vo.HealthStatusVO;
import org.springframework.stereotype.Component;

/**
 * 系统域管理器实现。
 *
 * @author Jesse Zen
 */
@Component
public class SystemManagerImpl implements SystemManager {

    private final SystemConvert systemConvert;

    public SystemManagerImpl(SystemConvert systemConvert) {
        this.systemConvert = systemConvert;
    }

    @Override
    public HealthStatusVO buildHealthStatus() {
        SystemInfoDO systemInfoDO = new SystemInfoDO();
        systemInfoDO.setStatus("UP");
        systemInfoDO.setMessage("scaffold-ready");
        return systemConvert.toHealthStatusVO(systemInfoDO);
    }
}
