package cn.edu.scnu.platform.biz.controller;

import cn.edu.scnu.platform.biz.model.dto.AuthLoginDTO;
import cn.edu.scnu.platform.biz.model.dto.AuthRegisterDTO;
import cn.edu.scnu.platform.biz.model.vo.AuthTokenVO;
import cn.edu.scnu.platform.biz.service.AuthService;
import cn.edu.scnu.platform.common.api.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证控制器。
 *
 * @author Jesse Zen
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController extends BaseController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ApiResponse<AuthTokenVO> register(@Valid @RequestBody AuthRegisterDTO authRegisterDTO) {
        return success(authService.register(authRegisterDTO));
    }

    @PostMapping("/login")
    public ApiResponse<AuthTokenVO> login(@Valid @RequestBody AuthLoginDTO authLoginDTO) {
        return success(authService.login(authLoginDTO));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        authService.logout();
        return success(null);
    }
}
