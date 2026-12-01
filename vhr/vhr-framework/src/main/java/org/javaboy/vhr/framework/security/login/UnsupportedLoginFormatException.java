package org.javaboy.vhr.framework.security.login;

import org.springframework.security.core.AuthenticationException;

public class UnsupportedLoginFormatException extends AuthenticationException {

    public UnsupportedLoginFormatException(String msg) {
        super(msg);
    }
}
