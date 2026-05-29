package cn.edu.scnu.platform.biz.model.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 用户资料更新 DTO。
 *
 * @author Jesse Zen
 */
public class UserProfileUpdateDTO {

    @Size(max = 64, message = "姓名长度不能超过64个字符")
    private String name;

    @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确")
    private String phone;

    @Size(max = 512, message = "头像地址长度不能超过512个字符")
    private String avatar;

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

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    @Override
    public String toString() {
        return "UserProfileUpdateDTO{"
                + "name='" + name + '\''
                + ", phone='" + phone + '\''
                + ", avatar='" + avatar + '\''
                + '}';
    }
}
