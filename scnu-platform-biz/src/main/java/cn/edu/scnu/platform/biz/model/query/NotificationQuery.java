package cn.edu.scnu.platform.biz.model.query;

/**
 * 通知查询条件。
 *
 * @author Jesse Zen
 */
public class NotificationQuery {

    private Long recipientUserId;
    private Boolean read;
    private Integer page;
    private Integer pageSize;
    private Integer offset;

    public Long getRecipientUserId() {
        return recipientUserId;
    }

    public void setRecipientUserId(Long recipientUserId) {
        this.recipientUserId = recipientUserId;
    }

    public Boolean getRead() {
        return read;
    }

    public void setRead(Boolean read) {
        this.read = read;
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

    public Integer getOffset() {
        return offset;
    }

    public void setOffset(Integer offset) {
        this.offset = offset;
    }

    @Override
    public String toString() {
        return "NotificationQuery{"
                + "recipientUserId=" + recipientUserId
                + ", read=" + read
                + ", page=" + page
                + ", pageSize=" + pageSize
                + ", offset=" + offset
                + '}';
    }
}
