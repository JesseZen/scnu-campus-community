package cn.edu.scnu.platform.biz.model.dataobject;

import java.time.LocalDateTime;

/**
 * 上传文件 DO。
 *
 * @author Jesse Zen
 */
public class UploadFileDO {

    private Long id;
    private Long uploaderId;
    private String uploadType;
    private String originalFileName;
    private String contentType;
    private Long fileSize;
    private String storageKey;
    private String publicUrl;
    private String status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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
        return "UploadFileDO{"
                + "id=" + id
                + ", uploaderId=" + uploaderId
                + ", uploadType='" + uploadType + '\''
                + ", originalFileName='" + originalFileName + '\''
                + ", contentType='" + contentType + '\''
                + ", fileSize=" + fileSize
                + ", storageKey='" + storageKey + '\''
                + ", publicUrl='" + publicUrl + '\''
                + ", status='" + status + '\''
                + ", createTime=" + createTime
                + ", updateTime=" + updateTime
                + '}';
    }
}
