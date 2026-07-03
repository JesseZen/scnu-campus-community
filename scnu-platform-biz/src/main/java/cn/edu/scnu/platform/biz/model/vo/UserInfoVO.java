package cn.edu.scnu.platform.biz.model.vo;

/**
 * 用户信息 VO。
 *
 * @author Jesse Zen
 */
public class UserInfoVO {

    private String id;
    private String studentId;
    private String name;
    private String phone;
    private String identity;
    private String avatar;
    private Long postCount;
    private Long commentCount;
    private String status;
    private String createTime;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getIdentity() {
        return identity;
    }

    public void setIdentity(String identity) {
        this.identity = identity;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public Long getPostCount() {
        return postCount;
    }

    public void setPostCount(Long postCount) {
        this.postCount = postCount;
    }

    public Long getCommentCount() {
        return commentCount;
    }

    public void setCommentCount(Long commentCount) {
        this.commentCount = commentCount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "UserInfoVO{"
                + "id='" + id + '\''
                + ", studentId='" + studentId + '\''
                + ", name='" + name + '\''
                + ", phone='" + phone + '\''
                + ", identity='" + identity + '\''
                + ", avatar='" + avatar + '\''
                + ", postCount=" + postCount
                + ", commentCount=" + commentCount
                + ", status='" + status + '\''
                + ", createTime='" + createTime + '\''
                + '}';
    }
}
