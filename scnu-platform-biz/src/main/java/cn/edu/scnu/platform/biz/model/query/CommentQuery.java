package cn.edu.scnu.platform.biz.model.query;

/**
 * 评论查询条件。
 *
 * @author Jesse Zen
 */
public class CommentQuery {

    private Long postId;
    private Integer page;
    private Integer pageSize;
    private String status;
    private Integer offset;

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getOffset() {
        return offset;
    }

    public void setOffset(Integer offset) {
        this.offset = offset;
    }

    @Override
    public String toString() {
        return "CommentQuery{"
                + "postId=" + postId
                + ", page=" + page
                + ", pageSize=" + pageSize
                + ", status='" + status + '\''
                + ", offset=" + offset
                + '}';
    }
}
