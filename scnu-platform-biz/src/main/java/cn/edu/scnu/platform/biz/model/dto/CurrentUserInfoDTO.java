package cn.edu.scnu.platform.biz.model.dto;

/**
 * 当前登录用户上下文 DTO。
 *
 * @author Jesse Zen
 */
public class CurrentUserInfoDTO {

    private Long id;
    private String studentId;
    private String name;
    private String phone;
    private String identity;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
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

    @Override
    public String toString() {
        return "CurrentUserInfoDTO{"
                + "id=" + id
                + ", studentId='" + studentId + '\''
                + ", name='" + name + '\''
                + ", phone='" + phone + '\''
                + ", identity='" + identity + '\''
                + '}';
    }
}
