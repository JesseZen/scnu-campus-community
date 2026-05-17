package cn.edu.scnu.platform.biz.controller;

import cn.edu.scnu.platform.biz.service.UploadService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 上传媒体访问控制器。
 *
 * @author Jesse Zen
 */
@RestController
public class UploadMediaController {

    private final UploadService uploadService;

    public UploadMediaController(UploadService uploadService) {
        this.uploadService = uploadService;
    }

    @GetMapping("/api/uploads/**")
    public ResponseEntity<Resource> accessUploadedFile(HttpServletRequest request) {
        return uploadService.loadAsResponse(request.getRequestURI());
    }
}
