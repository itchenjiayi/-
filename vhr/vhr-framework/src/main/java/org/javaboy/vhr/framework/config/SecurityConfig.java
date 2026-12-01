package org.javaboy.vhr.framework.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import org.javaboy.vhr.framework.entity.Hr;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.entity.Role;
import org.javaboy.vhr.framework.entity.vo.MenuWithRole;
import org.javaboy.vhr.framework.security.captcha.CaptchaException;
import org.javaboy.vhr.framework.security.captcha.CaptchaService;
import org.javaboy.vhr.framework.security.jwt.JwtAuthenticationFilter;
import org.javaboy.vhr.framework.security.jwt.JwtTokenBlacklistService;
import org.javaboy.vhr.framework.security.jwt.JwtTokenUtil;
import org.javaboy.vhr.framework.security.limit.LoginAttemptIdentity;
import org.javaboy.vhr.framework.security.limit.LoginAttemptService;
import org.javaboy.vhr.framework.security.limit.LoginGuardService;
import org.javaboy.vhr.framework.security.limit.LoginLockedException;
import org.javaboy.vhr.framework.security.login.JsonFilter;
import org.javaboy.vhr.framework.security.login.UnsupportedLoginFormatException;
import org.javaboy.vhr.framework.security.login.dto.LoginVO;
import org.javaboy.vhr.framework.service.IHrService;
import org.javaboy.vhr.framework.service.IMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.*;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.context.NullSecurityContextRepository;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
public class SecurityConfig {

    @Autowired
    IHrService hrService;
    @Autowired
    IMenuService menuService;
    @Autowired
    JwtTokenUtil jwtTokenUtil;
    @Autowired
    JwtTokenBlacklistService jwtTokenBlacklistService;
    @Autowired
    CaptchaService captchaService;
    @Autowired
    LoginAttemptService loginAttemptService;
    @Autowired
    LoginGuardService loginGuardService;
    @Autowired
    ObjectMapper objectMapper;

    @Value("${vhr.cors.allowed-origins:http://localhost:5173}")
    private String allowedOrigins;

    private final AntPathMatcher antPathMatcher = new AntPathMatcher();

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    JsonFilter jsonFilter() {
        JsonFilter jsonFilter = new JsonFilter(captchaService, loginGuardService, objectMapper);
        jsonFilter.setFilterProcessesUrl("/login");
        jsonFilter.setAuthenticationSuccessHandler((req, resp, auth) -> {
            resp.setContentType("application/json;charset=utf-8");
            Hr principal = (Hr) auth.getPrincipal();
            principal.setPassword(null);
            String token = jwtTokenUtil.generateToken(principal);
            resp.getWriter().write(objectMapper.writeValueAsString(RespBean.ok("登录成功", new LoginVO(token, principal))));
        });
        jsonFilter.setAuthenticationFailureHandler((req, resp, e) -> {
            resp.setContentType("application/json;charset=utf-8");
            String clientIp = loginAttemptService.resolveClientIp(req);
            String username = req.getAttribute(LoginAttemptIdentity.USERNAME_ATTRIBUTE) instanceof String value ? value : "";
            LoginAttemptIdentity identity = new LoginAttemptIdentity(clientIp, username);
            RespBean error = RespBean.error("登录失败");
            if (e instanceof LoginLockedException || e instanceof CaptchaException
                    || e instanceof UnsupportedLoginFormatException) {
                error.setMessage(e.getMessage());
            } else if (e instanceof BadCredentialsException) {
                error.setMessage("用户名或者密码输入错误，登录失败");
            } else if (e instanceof DisabledException) {
                error.setMessage("账户被禁用，登录失败");
            } else if (e instanceof LockedException) {
                error.setMessage("账户被锁定，登录失败");
            } else if (e instanceof AccountExpiredException) {
                error.setMessage("账户过期，登录失败");
            } else if (e instanceof CredentialsExpiredException) {
                error.setMessage("密码过期，登录失败");
            }
            if (!(e instanceof LoginLockedException) && !(e instanceof CaptchaException)
                    && !(e instanceof UnsupportedLoginFormatException)) {
                if (loginAttemptService.isLocked(identity)) {
                    error.setMessage("登录失败次数过多，请 " + loginAttemptService.remainingSeconds(identity) + " 秒后再试");
                } else {
                    error.setMessage(error.getMessage() + "，还可尝试 " + loginAttemptService.remainingAttempts(identity) + " 次");
                }
            }
            resp.getWriter().write(objectMapper.writeValueAsString(error));
        });
        jsonFilter.setAuthenticationManager(authenticationManager(passwordEncoder()));
        jsonFilter.setSecurityContextRepository(new NullSecurityContextRepository());
        return jsonFilter;
    }

    @Bean
    AuthenticationManager authenticationManager(PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(hrService);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }

    @Bean
    JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter(jwtTokenUtil, hrService, jwtTokenBlacklistService);
    }

    @Bean
    FilterRegistrationBean<JsonFilter> jsonFilterRegistration(JsonFilter jsonFilter) {
        FilterRegistrationBean<JsonFilter> registration = new FilterRegistrationBean<>(jsonFilter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(JwtAuthenticationFilter jwtAuthenticationFilter) {
        FilterRegistrationBean<JwtAuthenticationFilter> registration = new FilterRegistrationBean<>(jwtAuthenticationFilter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        List<String> origins = allowedOrigins == null ? List.of() : Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .toList();
        if (origins.isEmpty() || origins.contains("*")) {
            configuration.setAllowedOriginPatterns(List.of("*"));
        } else {
            configuration.setAllowedOrigins(origins);
        }
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeHttpRequests(p -> p
                        .requestMatchers("/login", "/logout", "/captcha").permitAll()
                        .requestMatchers("/menus").authenticated()
                        .anyRequest().access((authentication, object) -> {
                            Authentication auth = authentication.get();
                            if (auth == null || !auth.isAuthenticated()) {
                                return new AuthorizationDecision(false);
                            }
                            String requestURI = object.getRequest().getRequestURI();
                            boolean granted = menuService.getAllMenusWithRole().stream()
                                    .filter(menu -> antPathMatcher.match(menu.getUrl(), requestURI))
                                    .anyMatch(menu -> hasRequiredRole(menu, auth));
                            return new AuthorizationDecision(granted);
                        }))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, resp, ex) -> {
                            resp.setContentType("application/json;charset=utf-8");
                            resp.setStatus(401);
                            resp.getWriter().write(objectMapper.writeValueAsString(RespBean.error("尚未登录，请先登录")));
                        })
                        .accessDeniedHandler((req, resp, ex) -> {
                            resp.setContentType("application/json;charset=utf-8");
                            resp.setStatus(403);
                            resp.getWriter().write(objectMapper.writeValueAsString(RespBean.error("权限不足，禁止访问")));
                        }))
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessHandler((req, resp, auth) -> {
                            String token = bearerToken(req);
                            if (token != null) {
                                Claims claims = jwtTokenUtil.parseClaims(token);
                                if (claims != null && claims.getExpiration() != null) {
                                    jwtTokenBlacklistService.revoke(token, claims.getExpiration());
                                }
                            }
                            resp.setContentType("application/json;charset=utf-8");
                            Hr principal = auth != null && auth.getPrincipal() instanceof Hr hr ? hr : null;
                            if (principal != null) {
                                principal.setPassword(null);
                            }
                            resp.getWriter().write(objectMapper.writeValueAsString(RespBean.ok("注销成功", principal)));
                        }));
        http.addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);
        http.addFilterBefore(jsonFilter(), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    private boolean hasRequiredRole(MenuWithRole menu, Authentication auth) {
        List<Role> roles = menu.getRoles();
        if (roles == null || roles.isEmpty()) {
            return false;
        }
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> roles.stream().anyMatch(role -> authority.equals(role.getName())));
    }

    private String bearerToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}
