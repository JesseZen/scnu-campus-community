package cn.edu.scnu.platform.biz.controller;

import cn.edu.scnu.platform.biz.model.vo.HealthStatusVO;
import cn.edu.scnu.platform.biz.service.HealthCheckService;
import cn.edu.scnu.platform.common.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 健康检查控制器。
 *
 * @author Jesse Zen
 */
@RestController
@RequestMapping("/api")
public class HealthCheckController extends BaseController {

    private final HealthCheckService healthCheckService;

    public HealthCheckController(HealthCheckService healthCheckService) {
        this.healthCheckService = healthCheckService;
    }

    @GetMapping("/health")
    public ApiResponse<HealthStatusVO> health() {
        return success(healthCheckService.getHealthStatus());
    }
}
