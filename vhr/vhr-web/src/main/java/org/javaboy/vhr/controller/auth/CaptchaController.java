package org.javaboy.vhr.controller.auth;

import jakarta.servlet.http.HttpServletRequest;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.security.captcha.dto.CaptchaVO;
import org.javaboy.vhr.framework.security.captcha.CaptchaService;
import org.javaboy.vhr.framework.security.limit.LoginAttemptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 图形验证码接口，匿名可访问（permitAll）。
 */
@RestController
public class CaptchaController {

    @Autowired
    private CaptchaService captchaService;

    @Autowired
    private LoginAttemptService loginAttemptService;

    @GetMapping("/captcha")
    public RespBean getCaptcha(HttpServletRequest request) {
        CaptchaVO captcha = captchaService.generate(loginAttemptService.resolveClientIp(request));
        return RespBean.ok(null, captcha);
    }
}
