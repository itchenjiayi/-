package org.javaboy.vhr.framework.security.limit;

public record LoginAttemptIdentity(String clientIp, String username) {

    public static final String USERNAME_ATTRIBUTE = "vhr.login.username";
}
