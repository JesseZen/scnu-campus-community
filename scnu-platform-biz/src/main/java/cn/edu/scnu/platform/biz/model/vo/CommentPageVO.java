package cn.edu.scnu.platform.biz.model.vo;

import java.util.List;

/**
 * 评论分页 VO。
 *
 * @author Jesse Zen
 */
public class CommentPageVO {

    private List<CommentVO> records;
    private Long total;
    private Integer page;
    private Integer pageSize;

    public List<CommentVO> getRecords() {
        return records;
    }

    public void setRecords(List<CommentVO> records) {
        this.records = records;
    }

    public Long getTotal() {
        return total;
    }

    public void setTotal(Long total) {
        this.total = total;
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

    @Override
    public String toString() {
        return "CommentPageVO{"
                + "records=" + records
                + ", total=" + total
                + ", page=" + page
                + ", pageSize=" + pageSize
                + '}';
    }
}
