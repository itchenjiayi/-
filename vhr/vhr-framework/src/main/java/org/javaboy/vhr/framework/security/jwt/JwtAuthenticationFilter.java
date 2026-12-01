package org.javaboy.vhr.framework.security.jwt;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.javaboy.vhr.framework.service.IHrService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT 检票过滤器：每个请求进来先看看有没有带票，有票就验票并把用户恢复到当前线程。
 *
 * <p>为什么需要它？项目已经改成无状态（不再用 HttpSession 存登录信息），
 * 所以每个请求都得自己带上凭证。本过滤器就是负责把凭证换成 SecurityContextHolder 里的用户，
 * 后面的 MenuServiceImpl、OplogAspect 等业务代码完全不用改动，照旧从 SecurityContextHolder 取当前用户。
 *
 * <p>它在过滤器链中的位置：LogoutFilter 之后、JsonFilter 之前（见 SecurityConfig）。
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private static final String HEADER = "Authorization";
    private static final String PREFIX = "Bearer ";

    private final JwtTokenUtil jwtTokenUtil;
    private final IHrService hrService;
    private final JwtTokenBlacklistService jwtTokenBlacklistService;

    public JwtAuthenticationFilter(JwtTokenUtil jwtTokenUtil, IHrService hrService,
                                   JwtTokenBlacklistService jwtTokenBlacklistService) {
        this.jwtTokenUtil = jwtTokenUtil;
        this.hrService = hrService;
        this.jwtTokenBlacklistService = jwtTokenBlacklistService;
    }

    /**
     * 登录、登出和验证码请求不需要检票：
     * 登录请求由 JsonFilter 负责认证，如果前端残留了旧 token 还来检票，就白白多查一次库；
     * 登出请求在 LogoutFilter 阶段就被处理掉了；验证码接口匿名可访问，也不必为取验证码查库。
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return "/login".equals(path) || "/logout".equals(path) || "/captcha".equals(path);
    }

    /**
     * 检票流程：
     * <ol>
     *   <li>读取 Authorization 请求头，没有 Bearer 前缀就当匿名请求放行（后面由授权环节决定 401/403）；</li>
     *   <li>如果当前线程已经有登录身份，不重复设置；</li>
     *   <li>调 parseClaims 验票，并检查票据是否已被登出吊销；</li>
     *   <li>票有效则取 subject（用户名），查库拿到最新用户和角色；</li>
     *   <li>包装成已认证的 Authentication 放进 SecurityContextHolder，供后续业务代码使用。</li>
     * </ol>
     * 用户被删或查询异常时清空上下文，继续放行，最终由授权环节返回 401，而不是把 500 抛给前端。
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader(HEADER);
        if (header != null && header.startsWith(PREFIX) && SecurityContextHolder.getContext().getAuthentication() == null) {
            String token = header.substring(PREFIX.length());
            Claims claims = jwtTokenUtil.parseClaims(token);
            if (claims != null && claims.getSubject() != null && !jwtTokenBlacklistService.isRevoked(token)) {
                String username = claims.getSubject();
                try {
                    UserDetails userDetails = hrService.loadUserByUsername(username);
                    if (!userDetails.isEnabled()) {
                        throw new DisabledException("用户已禁用");
                    }
                    UsernamePasswordAuthenticationToken authentication = UsernamePasswordAuthenticationToken.authenticated(
                            userDetails, null, userDetails.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                } catch (UsernameNotFoundException e) {
                    log.warn("JWT 中的用户已不存在，忽略该票据：{}", username);
                    SecurityContextHolder.clearContext();
                } catch (DisabledException e) {
                    log.warn("JWT 对应用户已禁用，忽略该票据：{}", username);
                    SecurityContextHolder.clearContext();
                } catch (Exception e) {
                    log.error("JWT 认证失败", e);
                    SecurityContextHolder.clearContext();
                }
            }
        }
        filterChain.doFilter(request, response);
    }
}
