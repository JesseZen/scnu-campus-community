package cn.edu.scnu.platform.biz.service.impl;

import cn.edu.scnu.platform.biz.manager.SystemManager;
import cn.edu.scnu.platform.biz.model.vo.HealthStatusVO;
import cn.edu.scnu.platform.biz.service.HealthCheckService;
import org.springframework.stereotype.Service;

/**
 * 健康检查服务实现。
 *
 * @author Jesse Zen
 */
@Service
public class HealthCheckServiceImpl implements HealthCheckService {

    private final SystemManager systemManager;

    public HealthCheckServiceImpl(SystemManager systemManager) {
        this.systemManager = systemManager;
    }

    @Override
    public HealthStatusVO getHealthStatus() {
        return systemManager.buildHealthStatus();
    }
}
