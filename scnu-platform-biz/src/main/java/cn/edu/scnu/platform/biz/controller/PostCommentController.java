package cn.edu.scnu.platform.biz.controller;

import cn.edu.scnu.platform.biz.model.vo.CommentPageVO;
import cn.edu.scnu.platform.biz.model.vo.CommentVO;
import cn.edu.scnu.platform.biz.service.PostCommentService;
import cn.edu.scnu.platform.common.api.ApiResponse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 评论控制器。
 *
 * @author Jesse Zen
 */
@RestController
@RequestMapping({"/api/posts", "/posts"})
public class PostCommentController extends BaseController {

    private final PostCommentService postCommentService;

    public PostCommentController(PostCommentService postCommentService) {
        this.postCommentService = postCommentService;
    }

    @GetMapping("/{postId}/comments")
    public ApiResponse<CommentPageVO> list(@PathVariable("postId") Long postId,
            @RequestParam(name = "page", required = false) Integer page,
            @RequestParam(name = "pageSize", required = false) Integer pageSize) {
        return success(postCommentService.list(postId, page, pageSize));
    }

    @PostMapping(value = "/{postId}/comments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<CommentVO> create(@PathVariable("postId") Long postId,
            @RequestParam("content") String content,
            @RequestParam(value = "anonymous", required = false) Boolean anonymous,
            @RequestPart(value = "images", required = false) List<MultipartFile> images) {
        return success(postCommentService.create(postId, content, anonymous, images));
    }

    @PostMapping(value = "/{postId}/comments/{commentId}/reply", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<CommentVO> reply(@PathVariable("postId") Long postId,
            @PathVariable("commentId") Long commentId,
            @RequestParam("content") String content,
            @RequestParam(value = "anonymous", required = false) Boolean anonymous,
            @RequestPart(value = "images", required = false) List<MultipartFile> images) {
        return success(postCommentService.reply(postId, commentId, content, anonymous, images));
    }

    @DeleteMapping("/{postId}/comments/{commentId}")
    public ApiResponse<Void> delete(@PathVariable("postId") Long postId, @PathVariable("commentId") Long commentId) {
        postCommentService.delete(postId, commentId);
        return success(null);
    }
}
