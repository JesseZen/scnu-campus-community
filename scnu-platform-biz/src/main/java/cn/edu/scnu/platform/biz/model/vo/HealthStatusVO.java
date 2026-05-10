package cn.edu.scnu.platform.biz.model.vo;

/**
 * 健康状态视图对象。
 *
 * @author Jesse Zen
 */
public class HealthStatusVO {

    private String status;
    private String message;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "HealthStatusVO{"
                + "status='" + status + '\''
                + ", message='" + message + '\''
                + '}';
    }
}
