package cn.edu.scnu.platform.biz.service;

import cn.edu.scnu.platform.biz.model.vo.CommentPageVO;
import cn.edu.scnu.platform.biz.model.vo.CommentVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 评论服务。
 *
 * @author Jesse Zen
 */
public interface PostCommentService {

    /**
     * 发表评论。
     *
     * @param postId 帖子主键
     * @param content 评论内容
     * @param anonymous 匿名标记
     * @param images 图片列表
     * @return 评论
     */
    CommentVO create(Long postId, String content, Boolean anonymous, List<MultipartFile> images);

    /**
     * 回复评论。
     *
     * @param postId 帖子主键
     * @param commentId 目标评论主键
     * @param content 评论内容
     * @param anonymous 匿名标记
     * @param images 图片列表
     * @return 评论
     */
    CommentVO reply(Long postId, Long commentId, String content, Boolean anonymous, List<MultipartFile> images);

    /**
     * 查询评论列表。
     *
     * @param postId 帖子主键
     * @param page 页码
     * @param pageSize 每页大小
     * @return 评论分页
     */
    CommentPageVO list(Long postId, Integer page, Integer pageSize);

    /**
     * 删除评论。
     *
     * @param postId 帖子主键
     * @param commentId 评论主键
     */
    void delete(Long postId, Long commentId);
}
