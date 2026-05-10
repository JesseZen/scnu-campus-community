package cn.edu.scnu.platform.biz.service;

import cn.edu.scnu.platform.biz.model.vo.HealthStatusVO;

/**
 * 健康检查服务。
 *
 * @author Jesse Zen
 */
public interface HealthCheckService {

    /**
     * 获取系统健康状态。
     *
     * @return 系统健康状态
     */
    HealthStatusVO getHealthStatus();
}
