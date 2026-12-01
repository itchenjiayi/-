package org.javaboy.vhr.framework.security.limit;

import org.springframework.security.core.AuthenticationException;

/**
 * 登录失败次数达到阈值后抛出的异常。
 */
public class LoginLockedException extends AuthenticationException {

    public LoginLockedException(String message) {
        super(message);
    }
}
