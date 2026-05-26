package cn.edu.scnu.platform.biz.model.vo;

/**
 * 未读通知数 VO。
 *
 * @author Jesse Zen
 */
public class UnreadNotificationCountVO {

    private Long count;

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }

    @Override
    public String toString() {
        return "UnreadNotificationCountVO{"
                + "count=" + count
                + '}';
    }
}
