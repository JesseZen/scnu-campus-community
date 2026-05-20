package cn.edu.scnu.platform.biz.model.query;

/**
 * 帖子查询条件。
 *
 * @author Jesse Zen
 */
public class PostQuery {

    private Integer page;
    private Integer pageSize;
    private String category;
    private Long authorId;
    private String keyword;
    private String status;
    private Integer offset;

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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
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
        return "PostQuery{"
                + "page=" + page
                + ", pageSize=" + pageSize
                + ", category='" + category + '\''
                + ", authorId=" + authorId
                + ", keyword='" + keyword + '\''
                + ", status='" + status + '\''
                + ", offset=" + offset
                + '}';
    }
}
