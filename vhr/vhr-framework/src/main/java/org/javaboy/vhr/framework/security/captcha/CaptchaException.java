package org.javaboy.vhr.framework.security.captcha;

import org.springframework.security.core.AuthenticationException;

/**
 * 验证码校验失败异常，由 CaptchaService 抛出，交给 failureHandler 统一返回 JSON。
 */
public class CaptchaException extends AuthenticationException {

    public CaptchaException(String message) {
        super(message);
    }
}
