package cn.edu.scnu.platform.biz.controller;

import cn.edu.scnu.platform.biz.model.dto.UserProfileUpdateDTO;
import cn.edu.scnu.platform.biz.model.vo.UserInfoVO;
import cn.edu.scnu.platform.biz.service.AuthService;
import cn.edu.scnu.platform.biz.service.UserProfileService;
import cn.edu.scnu.platform.common.api.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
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
    private final UserProfileService userProfileService;

    public UserController(AuthService authService, UserProfileService userProfileService) {
        this.authService = authService;
        this.userProfileService = userProfileService;
    }

    @GetMapping("/me")
    public ApiResponse<UserInfoVO> getCurrentUser() {
        return success(authService.getCurrentUser());
    }

    @GetMapping("/{id}")
    public ApiResponse<UserInfoVO> getUserProfile(@PathVariable("id") Long id) {
        return success(userProfileService.getUserProfile(id));
    }

    @PutMapping("/profile")
    public ApiResponse<UserInfoVO> updateProfile(@Valid @RequestBody UserProfileUpdateDTO userProfileUpdateDTO) {
        return success(userProfileService.updateCurrentUserProfile(userProfileUpdateDTO));
    }
}
