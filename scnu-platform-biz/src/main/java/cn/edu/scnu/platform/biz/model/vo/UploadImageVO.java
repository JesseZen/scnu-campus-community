package cn.edu.scnu.platform.biz.model.vo;

/**
 * 上传图片响应 VO。
 *
 * @author Jesse Zen
 */
public class UploadImageVO {

    private String url;

    public UploadImageVO() {
    }

    public UploadImageVO(String url) {
        this.url = url;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    @Override
    public String toString() {
        return "UploadImageVO{"
                + "url='" + url + '\''
                + '}';
    }
}
