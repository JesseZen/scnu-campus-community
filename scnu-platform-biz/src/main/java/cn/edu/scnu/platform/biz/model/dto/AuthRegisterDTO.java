package cn.edu.scnu.platform.biz.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 注册请求 DTO。
 *
 * @author Jesse Zen
 */
public class AuthRegisterDTO {

    @NotBlank(message = "学号或工号不能为空")
    @Pattern(regexp = "^\\d{10,12}$", message = "学号或工号格式不正确")
    private String studentId;

    @NotBlank(message = "姓名不能为空")
    @Size(max = 64, message = "姓名长度不能超过64个字符")
    private String name;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确")
    private String phone;

    /**
     * Retained for compatibility with older clients. Public registration always creates a student account.
     */
    private String identity;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在6到20位之间")
    private String password;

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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "AuthRegisterDTO{"
                + "studentId='" + studentId + '\''
                + ", name='" + name + '\''
                + ", phone='" + phone + '\''
                + ", identity='" + identity + '\''
                + '}';
    }
}
