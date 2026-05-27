package cn.edu.scnu.platform.biz.controller;

import cn.edu.scnu.platform.biz.model.vo.NotificationPageVO;
import cn.edu.scnu.platform.biz.model.vo.UnreadNotificationCountVO;
import cn.edu.scnu.platform.biz.service.UserNotificationService;
import cn.edu.scnu.platform.common.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户通知控制器。
 *
 * @author Jesse Zen
 */
@RestController
@RequestMapping({"/api/notifications", "/notifications"})
public class UserNotificationController extends BaseController {

    private final UserNotificationService userNotificationService;

    public UserNotificationController(UserNotificationService userNotificationService) {
        this.userNotificationService = userNotificationService;
    }

    @GetMapping
    public ApiResponse<NotificationPageVO> list(@RequestParam(name = "page", required = false) Integer page,
            @RequestParam(name = "pageSize", required = false) Integer pageSize) {
        return success(userNotificationService.list(page, pageSize));
    }

    @PutMapping("/{id}/read")
    public ApiResponse<Void> markRead(@PathVariable("id") Long id) {
        userNotificationService.markRead(id);
        return success(null);
    }

    @PutMapping("/read-all")
    public ApiResponse<Void> markAllRead() {
        userNotificationService.markAllRead();
        return success(null);
    }

    @GetMapping("/unread-count")
    public ApiResponse<UnreadNotificationCountVO> unreadCount() {
        return success(userNotificationService.unreadCount());
    }
}
