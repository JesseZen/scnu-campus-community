package cn.edu.scnu.platform.biz.model.vo;

/**
 * 登录令牌响应 VO。
 *
 * @author Jesse Zen
 */
public class AuthTokenVO {

    private String token;
    private UserInfoVO userInfo;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public UserInfoVO getUserInfo() {
        return userInfo;
    }

    public void setUserInfo(UserInfoVO userInfo) {
        this.userInfo = userInfo;
    }

    @Override
    public String toString() {
        return "AuthTokenVO{"
                + "token='" + token + '\''
                + ", userInfo=" + userInfo
                + '}';
    }
}
