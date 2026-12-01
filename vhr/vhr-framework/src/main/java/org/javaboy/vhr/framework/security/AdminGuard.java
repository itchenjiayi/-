package org.javaboy.vhr.framework.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AdminGuard {

    public void requireAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities().stream()
                .noneMatch(authority -> "ROLE_admin".equals(authority.getAuthority()))) {
            throw new AccessDeniedException("权限不足");
        }
    }
}
