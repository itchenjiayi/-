package org.javaboy.vhr.framework.security.limit;

import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.javaboy.vhr.framework.security.captcha.CaptchaException;
import org.javaboy.vhr.framework.security.login.UnsupportedLoginFormatException;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoginAttemptAspect {

    private final LoginAttemptService loginAttemptService;

    public LoginAttemptAspect(LoginAttemptService loginAttemptService) {
        this.loginAttemptService = loginAttemptService;
    }

    @Around("@annotation(org.javaboy.vhr.framework.security.limit.LoginAttemptGuarded)")
    public Object guard(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();
        if (args.length == 0 || !(args[0] instanceof HttpServletRequest request)) {
            return joinPoint.proceed();
        }
        String username = args.length > 1 && args[1] instanceof String value ? value : "";
        LoginAttemptIdentity identity = new LoginAttemptIdentity(loginAttemptService.resolveClientIp(request), username);
        if (loginAttemptService.isLocked(identity)) {
            throw new LoginLockedException("登录失败次数过多，请 " + loginAttemptService.remainingSeconds(identity) + " 秒后再试");
        }
        try {
            Object result = joinPoint.proceed();
            loginAttemptService.clear(identity);
            return result;
        } catch (Throwable e) {
            if (!(e instanceof LoginLockedException)
                    && !(e instanceof CaptchaException)
                    && !(e instanceof UnsupportedLoginFormatException)) {
                loginAttemptService.recordFailure(identity);
            }
            throw e;
        }
    }
}
