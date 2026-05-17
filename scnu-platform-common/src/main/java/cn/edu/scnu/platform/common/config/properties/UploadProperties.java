package cn.edu.scnu.platform.common.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 上传模块配置属性。
 *
 * @author Jesse Zen
 */
@ConfigurationProperties(prefix = "scnu.upload")
public class UploadProperties {

    private String storageMode;
    private String publicBaseUrl;
    private Long maxFileSize;
    private String localDirectory;

    public String getStorageMode() {
        return storageMode;
    }

    public void setStorageMode(String storageMode) {
        this.storageMode = storageMode;
    }

    public String getPublicBaseUrl() {
        return publicBaseUrl;
    }

    public void setPublicBaseUrl(String publicBaseUrl) {
        this.publicBaseUrl = publicBaseUrl;
    }

    public Long getMaxFileSize() {
        return maxFileSize;
    }

    public void setMaxFileSize(Long maxFileSize) {
        this.maxFileSize = maxFileSize;
    }

    public String getLocalDirectory() {
        return localDirectory;
    }

    public void setLocalDirectory(String localDirectory) {
        this.localDirectory = localDirectory;
    }
}
