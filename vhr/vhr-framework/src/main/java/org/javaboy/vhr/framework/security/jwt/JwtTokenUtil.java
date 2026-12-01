package org.javaboy.vhr.framework.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.javaboy.vhr.framework.entity.Hr;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

/**
 * JWT 票据工具：只负责两件事——签发票据、验证票据。
 *
 * <p>JWT 由三段组成：头部.载荷.签名。载荷里放的是明文信息（只是 Base64 编码，不是加密），
 * 所以绝对不能往里放密码等敏感数据；签名的作用是防篡改，密钥泄露等于票据可以伪造。
 *
 * <p>本项目只往载荷里放用户名（subject）、用户 id（{@link #CLAIM_ID}）、
 * 票据 id（{@link #CLAIM_JTI}）和时间戳，不放角色。角色每次请求都重新查库，这样权限改动能立刻生效。
 *
 * <p>验票统一走 {@link #parseClaims(String)}，签名校验和过期检查在 jjwt 内部完成，
 * 一张票只解析一次，避免原先 validate + getUsername 解析两遍的浪费。
 */
@Component
public class JwtTokenUtil {

    /** 载荷中存放用户 id 的键，集中定义避免各处硬编码字符串 */
    public static final String CLAIM_ID = "id";
    public static final String CLAIM_JTI = "jti";

    private final JwtProperties properties;
    private final SecretKey key;

    /**
     * Spring 创建本 bean 时执行一次：把配置里的字符串密钥转成签名用的 SecretKey。
     * jjwt 会根据密钥长度自动选择 HS256/HS384/HS512，密钥太短会直接抛 WeakKeyException。
     */
    public JwtTokenUtil(JwtProperties properties) {
        this.properties = properties;
        this.key = Keys.hmacShaKeyFor(properties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 登录成功后签发票据。
     *
     * <p>subject 放用户名，后续验票时用它去查库拿到完整用户（含角色）；
     * id 一并放进载荷，方便以后按 id 查用户或做缓存 key。
     *
     * @param hr 已通过密码校验的登录用户
     * @return 形如 xxx.yyy.zzz 的紧凑字符串，由登录接口返回给前端保存
     */
    public String generateToken(Hr hr) {
        Date now = new Date();
        return Jwts.builder()
                .subject(hr.getUsername())
                .claim(CLAIM_ID, hr.getId())
                .claim(CLAIM_JTI, UUID.randomUUID().toString())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + properties.getExpiration()))
                .signWith(key)
                .compact();
    }

    /**
     * 验票并解析出载荷，整张票只解析一次。
     *
     * <p>verifyWith 用同一把密钥验签：签名不对、被篡改、格式错误、已过期都会抛异常，
     * 这里统一转成 null，表示"票据无效"，调用方只需要判断 null 即可。
     *
     * @return 票据有效时返回载荷 Claims，无效时返回 null
     */
    public Claims parseClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }
}
