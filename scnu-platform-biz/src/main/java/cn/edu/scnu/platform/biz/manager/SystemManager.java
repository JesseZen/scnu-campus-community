package cn.edu.scnu.platform.biz.manager;

import cn.edu.scnu.platform.biz.model.vo.HealthStatusVO;

/**
 * 系统域管理器。
 *
 * @author Jesse Zen
 */
public interface SystemManager {

    /**
     * 构建健康检查结果。
     *
     * @return 健康检查结果
     */
    HealthStatusVO buildHealthStatus();
}
