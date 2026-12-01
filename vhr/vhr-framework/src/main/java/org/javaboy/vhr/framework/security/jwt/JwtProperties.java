package org.javaboy.vhr.framework.security.jwt;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT 配置，对应 application.yaml 中的 vhr.jwt.*。
 *
 * <p>secret：签名密钥，至少 32 字节（本项目长度会自动选用 HS384），生产环境必须替换；
 * expiration：票据有效期，单位毫秒，当前配置为 86400000（24 小时）。
 */
@Component
@ConfigurationProperties(prefix = "vhr.jwt")
public class JwtProperties {

    private String secret;
    private long expiration;

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public long getExpiration() {
        return expiration;
    }

    public void setExpiration(long expiration) {
        this.expiration = expiration;
    }
}
