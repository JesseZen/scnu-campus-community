package cn.edu.scnu.platform.biz.controller;

import cn.edu.scnu.platform.biz.model.vo.UserInfoVO;
import cn.edu.scnu.platform.biz.service.AuthService;
import cn.edu.scnu.platform.common.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户控制器。
 *
 * @author Jesse Zen
 */
@RestController
@RequestMapping("/api/users")
public class UserController extends BaseController {

    private final AuthService authService;

    public UserController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/me")
    public ApiResponse<UserInfoVO> getCurrentUser() {
        return success(authService.getCurrentUser());
    }
}
