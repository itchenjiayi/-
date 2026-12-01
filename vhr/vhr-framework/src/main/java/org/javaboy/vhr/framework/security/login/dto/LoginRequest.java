package org.javaboy.vhr.framework.security.login.dto;

/**
 * 登录请求 DTO：在原有 username/password 基础上增加验证码字段。
 */
public class LoginRequest {

    private String username;
    private String password;
    private String captchaId;
    private String captcha;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getCaptchaId() {
        return captchaId;
    }

    public void setCaptchaId(String captchaId) {
        this.captchaId = captchaId;
    }

    public String getCaptcha() {
        return captcha;
    }

    public void setCaptcha(String captcha) {
        this.captcha = captcha;
    }
}
