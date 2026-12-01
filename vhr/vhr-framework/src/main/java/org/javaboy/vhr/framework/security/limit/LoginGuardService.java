package org.javaboy.vhr.framework.security.limit;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

import java.util.function.Supplier;

@Service
public class LoginGuardService {

    @LoginAttemptGuarded
    public <T> T execute(HttpServletRequest request, String username, Supplier<T> action) {
        return action.get();
    }
}
