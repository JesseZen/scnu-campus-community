package cn.edu.scnu.platform.biz.model.dataobject;

import java.time.LocalDateTime;

/**
 * 帖子图片 DO。
 *
 * @author Jesse Zen
 */
public class PostImageDO {

    private Long id;
    private Long postId;
    private String imageUrl;
    private Integer sortOrder;
    private LocalDateTime createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "PostImageDO{"
                + "id=" + id
                + ", postId=" + postId
                + ", imageUrl='" + imageUrl + '\''
                + ", sortOrder=" + sortOrder
                + ", createTime=" + createTime
                + '}';
    }
}
