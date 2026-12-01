package org.javaboy.vhr.framework.security.captcha.dto;

/**
 * 图形验证码响应：captchaId 用于定位 Redis 中的答案，image 是可直接显示的 base64 图片。
 */
public class CaptchaVO {

    private String captchaId;
    private String image;

    public CaptchaVO() {
    }

    public CaptchaVO(String captchaId, String image) {
        this.captchaId = captchaId;
        this.image = image;
    }

    public String getCaptchaId() {
        return captchaId;
    }

    public void setCaptchaId(String captchaId) {
        this.captchaId = captchaId;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }
}
