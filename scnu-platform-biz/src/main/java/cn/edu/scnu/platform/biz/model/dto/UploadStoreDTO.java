package cn.edu.scnu.platform.biz.model.dto;

import java.time.LocalDateTime;

/**
 * 上传存储结果 DTO。
 *
 * @author Jesse Zen
 */
public class UploadStoreDTO {

    private Long uploaderId;
    private String uploadType;
    private String originalFileName;
    private String contentType;
    private Long fileSize;
    private String storageKey;
    private String publicUrl;
    private String localPath;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public Long getUploaderId() {
        return uploaderId;
    }

    public void setUploaderId(Long uploaderId) {
        this.uploaderId = uploaderId;
    }

    public String getUploadType() {
        return uploadType;
    }

    public void setUploadType(String uploadType) {
        this.uploadType = uploadType;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public String getStorageKey() {
        return storageKey;
    }

    public void setStorageKey(String storageKey) {
        this.storageKey = storageKey;
    }

    public String getPublicUrl() {
        return publicUrl;
    }

    public void setPublicUrl(String publicUrl) {
        this.publicUrl = publicUrl;
    }

    public String getLocalPath() {
        return localPath;
    }

    public void setLocalPath(String localPath) {
        this.localPath = localPath;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public String toString() {
        return "UploadStoreDTO{"
                + "uploaderId=" + uploaderId
                + ", uploadType='" + uploadType + '\''
                + ", originalFileName='" + originalFileName + '\''
                + ", contentType='" + contentType + '\''
                + ", fileSize=" + fileSize
                + ", storageKey='" + storageKey + '\''
                + ", publicUrl='" + publicUrl + '\''
                + ", localPath='" + localPath + '\''
                + ", createTime=" + createTime
                + ", updateTime=" + updateTime
                + '}';
    }
}
