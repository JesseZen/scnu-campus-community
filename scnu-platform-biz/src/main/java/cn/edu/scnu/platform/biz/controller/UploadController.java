package cn.edu.scnu.platform.biz.controller;

import cn.edu.scnu.platform.biz.model.vo.UploadImageVO;
import cn.edu.scnu.platform.biz.service.UploadService;
import cn.edu.scnu.platform.common.api.ApiResponse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 上传控制器。
 *
 * @author Jesse Zen
 */
@RestController
@RequestMapping("/api/upload")
public class UploadController extends BaseController {

    private final UploadService uploadService;

    public UploadController(UploadService uploadService) {
        this.uploadService = uploadService;
    }

    @PostMapping(value = "/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<UploadImageVO> uploadImage(@RequestPart("file") MultipartFile file,
            @RequestParam(value = "type", required = false) String type) {
        return success(uploadService.uploadImage(file, type));
    }
}
