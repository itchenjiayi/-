package org.javaboy.vhr.framework.security.login;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.javaboy.vhr.framework.security.captcha.CaptchaService;
import org.javaboy.vhr.framework.security.limit.LoginAttemptIdentity;
import org.javaboy.vhr.framework.security.limit.LoginGuardService;
import org.javaboy.vhr.framework.security.login.dto.LoginRequest;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;

public class JsonFilter extends UsernamePasswordAuthenticationFilter {

    private static final int MAX_LOGIN_BODY_BYTES = 8192;

    private final CaptchaService captchaService;
    private final LoginGuardService loginGuardService;
    private final ObjectMapper objectMapper;

    public JsonFilter(CaptchaService captchaService, LoginGuardService loginGuardService, ObjectMapper objectMapper) {
        this.captchaService = captchaService;
        this.loginGuardService = loginGuardService;
        this.objectMapper = objectMapper;
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) throws AuthenticationException {
        if (!"POST".equals(request.getMethod())) {
            throw new AuthenticationServiceException("Authentication method not supported: " + request.getMethod());
        }
        String contentType = request.getContentType();
        if (contentType != null && contentType.toLowerCase().startsWith("application/json")) {
            try {
                InputStream body = new LimitedInputStream(request.getInputStream(), MAX_LOGIN_BODY_BYTES);
                LoginRequest loginRequest = objectMapper.readValue(body, LoginRequest.class);
                String username = loginRequest.getUsername() == null ? "" : loginRequest.getUsername().trim();
                String password = loginRequest.getPassword() == null ? "" : loginRequest.getPassword();
                request.setAttribute(LoginAttemptIdentity.USERNAME_ATTRIBUTE, username);
                UsernamePasswordAuthenticationToken authRequest =
                        UsernamePasswordAuthenticationToken.unauthenticated(username, password);
                setDetails(request, authRequest);
                return loginGuardService.execute(request, username, () -> {
                    captchaService.verify(loginRequest.getCaptchaId(), loginRequest.getCaptcha());
                    return this.getAuthenticationManager().authenticate(authRequest);
                });
            } catch (IOException e) {
                throw new AuthenticationServiceException("登录请求体解析失败", e);
            }
        }
        throw new UnsupportedLoginFormatException("仅支持 application/json 登录请求");
    }

    private static class LimitedInputStream extends FilterInputStream {
        private int remaining;

        private LimitedInputStream(InputStream in, int limit) {
            super(in);
            this.remaining = limit;
        }

        @Override
        public int read() throws IOException {
            if (remaining <= 0) {
                throw new IOException("登录请求体过大");
            }
            int value = super.read();
            if (value != -1) {
                remaining--;
            }
            return value;
        }

        @Override
        public int read(byte[] buffer, int offset, int length) throws IOException {
            if (length == 0) {
                return 0;
            }
            if (remaining <= 0) {
                throw new IOException("登录请求体过大");
            }
            int count = super.read(buffer, offset, Math.min(length, remaining));
            if (count > 0) {
                remaining -= count;
            }
            return count;
        }
    }
}
