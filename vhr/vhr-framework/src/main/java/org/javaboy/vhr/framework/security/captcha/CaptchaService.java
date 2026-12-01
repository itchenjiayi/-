package org.javaboy.vhr.framework.security.captcha;

import org.javaboy.vhr.framework.security.captcha.dto.CaptchaVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.UUID;

@Service
public class CaptchaService {

    private static final String KEY_PREFIX = "vhr:captcha:";
    private static final int WIDTH = 150;
    private static final int HEIGHT = 50;
    private static final int CODE_LENGTH = 6;
    private static final String CHARS = "0123456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final SecureRandom RANDOM = new SecureRandom();

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private CaptchaRateLimitService captchaRateLimitService;

    @Value("${vhr.captcha.ttl-seconds:300}")
    private long ttlSeconds;

    public CaptchaVO generate(String clientIp) {
        captchaRateLimitService.check(clientIp);
        String captchaId = UUID.randomUUID().toString().replace("-", "");
        String code = randomCode();
        String image = drawImage(code);
        try {
            redisTemplate.opsForValue().set(KEY_PREFIX + captchaId, code, Duration.ofSeconds(ttlSeconds));
        } catch (DataAccessException e) {
            throw new CaptchaException("验证码服务暂不可用，请稍后再试");
        }
        return new CaptchaVO(captchaId, image);
    }

    public void verify(String captchaId, String captcha) {
        if (captchaId == null || captchaId.isBlank()) {
            throw new CaptchaException("验证码已失效，请刷新验证码");
        }
        if (captcha == null || captcha.isBlank()) {
            throw new CaptchaException("请输入验证码");
        }
        String key = KEY_PREFIX + captchaId;
        String expected;
        try {
            expected = redisTemplate.opsForValue().getAndDelete(key);
        } catch (DataAccessException e) {
            throw new CaptchaException("验证码服务暂不可用，请稍后再试");
        }
        if (expected == null) {
            throw new CaptchaException("验证码已过期，请刷新验证码");
        }
        if (!expected.equalsIgnoreCase(captcha.trim())) {
            throw new CaptchaException("验证码输入错误");
        }
    }

    private String randomCode() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
        }
        return sb.toString();
    }

    private String drawImage(String code) {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, WIDTH, HEIGHT);
        for (int i = 0; i < 14; i++) {
            g.setColor(new Color(RANDOM.nextInt(180), RANDOM.nextInt(180), RANDOM.nextInt(180)));
            g.drawLine(RANDOM.nextInt(WIDTH), RANDOM.nextInt(HEIGHT),
                    RANDOM.nextInt(WIDTH), RANDOM.nextInt(HEIGHT));
        }
        for (int i = 0; i < 80; i++) {
            g.setColor(new Color(RANDOM.nextInt(200), RANDOM.nextInt(200), RANDOM.nextInt(200)));
            g.fillRect(RANDOM.nextInt(WIDTH), RANDOM.nextInt(HEIGHT), 1, 1);
        }
        g.setFont(new Font("Arial", Font.BOLD, 24));
        for (int i = 0; i < code.length(); i++) {
            int x = 10 + i * 23;
            int y = 34 + RANDOM.nextInt(5);
            AffineTransform original = g.getTransform();
            g.rotate(RANDOM.nextDouble() * 0.5 - 0.25, x, y);
            g.setColor(new Color(RANDOM.nextInt(70), RANDOM.nextInt(70), RANDOM.nextInt(70)));
            g.drawString(String.valueOf(code.charAt(i)), x, y);
            g.setTransform(original);
        }
        g.dispose();
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            if (!ImageIO.write(image, "png", out)) {
                throw new IllegalStateException("验证码图片编码失败");
            }
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (IOException e) {
            throw new IllegalStateException("生成验证码图片失败", e);
        }
    }
}
