package cn.edu.scnu.platform.biz.model.dataobject;

/**
 * 系统信息 DO。
 *
 * @author Jesse Zen
 */
public class SystemInfoDO {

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
        return "SystemInfoDO{"
                + "status='" + status + '\''
                + ", message='" + message + '\''
                + '}';
    }
}
