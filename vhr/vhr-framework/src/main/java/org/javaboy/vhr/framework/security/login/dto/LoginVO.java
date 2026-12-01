package org.javaboy.vhr.framework.security.login.dto;

import org.javaboy.vhr.framework.entity.Hr;

/**
 * 登录响应数据：把票据和用户信息打包在一起返回给前端。
 *
 * <p>为什么不直接把 token 塞进 Hr 实体？实体要跟数据库表一一对应，
 * 加个 token 字段会污染实体；单独建一个 VO，响应结构清晰，以后要加刷新令牌也方便扩展。
 *
 * <p>前端拿到后把 token 和 hr 分别存进 sessionStorage，请求时自动带 Authorization 头。
 */
public class LoginVO {

    private String token;
    private Hr hr;

    public LoginVO() {
    }

    public LoginVO(String token, Hr hr) {
        this.token = token;
        this.hr = hr;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Hr getHr() {
        return hr;
    }

    public void setHr(Hr hr) {
        this.hr = hr;
    }
}
