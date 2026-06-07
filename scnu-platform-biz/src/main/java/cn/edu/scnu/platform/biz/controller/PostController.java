package cn.edu.scnu.platform.biz.controller;

import cn.edu.scnu.platform.biz.model.dto.PostCreateDTO;
import cn.edu.scnu.platform.biz.model.dto.PostEssenceUpdateDTO;
import cn.edu.scnu.platform.biz.model.dto.PostTopUpdateDTO;
import cn.edu.scnu.platform.biz.model.vo.PostPageVO;
import cn.edu.scnu.platform.biz.model.vo.PostVO;
import cn.edu.scnu.platform.biz.service.PostService;
import cn.edu.scnu.platform.common.api.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 帖子控制器。
 *
 * @author Jesse Zen
 */
@RestController
@RequestMapping({"/api/posts", "/posts"})
public class PostController extends BaseController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<PostVO> create(@Valid @RequestBody PostCreateDTO postCreateDTO) {
        return success(postService.create(postCreateDTO));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<PostVO> create(@RequestParam("title") String title,
            @RequestParam("content") String content,
            @RequestParam("category") String category,
            @RequestParam(value = "anonymous", required = false) Boolean anonymous,
            @RequestPart(value = "images", required = false) List<MultipartFile> images) {
        return success(postService.create(title, content, category, anonymous, images));
    }

    @GetMapping
    public ApiResponse<PostPageVO> list(@RequestParam(name = "page", required = false) Integer page,
            @RequestParam(name = "pageSize", required = false) Integer pageSize,
            @RequestParam(name = "userId", required = false) Long userId) {
        return success(postService.list(page, pageSize, userId));
    }

    @GetMapping("/category/{category}")
    public ApiResponse<PostPageVO> listByCategory(@PathVariable("category") String category,
            @RequestParam(name = "page", required = false) Integer page,
            @RequestParam(name = "pageSize", required = false) Integer pageSize) {
        return success(postService.listByCategory(category, page, pageSize));
    }

    @GetMapping("/{id}")
    public ApiResponse<PostVO> detail(@PathVariable("id") Long id) {
        return success(postService.detail(id));
    }

    @GetMapping("/search")
    public ApiResponse<PostPageVO> search(@RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "category", required = false) String category,
            @RequestParam(name = "page", required = false) Integer page,
            @RequestParam(name = "pageSize", required = false) Integer pageSize) {
        return success(postService.search(keyword, category, page, pageSize));
    }

    @PutMapping("/{id}/top")
    public ApiResponse<PostVO> updateTop(@PathVariable("id") Long id, @Valid @RequestBody PostTopUpdateDTO updateDTO) {
        return success(postService.updateTop(id, updateDTO.getTop()));
    }

    @PutMapping("/{id}/essence")
    public ApiResponse<PostVO> updateEssence(@PathVariable("id") Long id,
            @Valid @RequestBody PostEssenceUpdateDTO updateDTO) {
        return success(postService.updateEssence(id, updateDTO.getEssence()));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") Long id) {
        postService.delete(id);
        return success(null);
    }
}
