package org.javaboy.vhr.framework.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.javaboy.vhr.framework.entity.RespBean;
import org.javaboy.vhr.framework.security.captcha.CaptchaException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器。
 *
 * <p>它是异常"冒到最外层"时的统一兜底：Controller / Service 里没人处理的异常，
 * 由 Spring MVC 交给这里，转换成前端约定的 {@link RespBean}，避免直接把异常堆栈丢给前端。
 *
 * <p>位置关系（从外到内）：
 * <pre>
 *   Filter / 拦截器
 *     @RestControllerAdvice（本类）  ← 最外兜底，只在异常冒到这里时执行
 *       日志切面
 *         缓存切面
 *           事务切面 @Transactional
 *             业务方法（抛 BusinessException）
 * </pre>
 *
 * <p>注意：
 * <ul>
 *   <li>本类只能捕获"进入 Controller 之后"的异常；Spring Security 过滤器里抛出的
 *       认证/授权异常不经过这里，仍由 SecurityConfig 里的处理器负责。</li>
 *   <li>事务是否回滚在进入事务切面时就按异常类型决定了，与这里无关；
 *       这里只负责"出链时把异常翻译成 HTTP 响应"。</li>
 * </ul>
 */
@RestControllerAdvice
//贴在类上，等于告诉 Spring：「这个类是全局异常处理组件」。
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 业务异常：可预期的失败，只记 warn，不打印堆栈，把 message 原样返回给前端。
     */
    @ExceptionHandler(CaptchaException.class)
    public RespBean handleCaptchaException(CaptchaException e) {
        return RespBean.error(e.getMessage());
    }

    @ExceptionHandler(BusinessException.class)//处理什么类型异常事件
    public RespBean handleBusinessException(BusinessException e, HttpServletRequest request) {//e为异常类似 re为请求对象
        log.warn("业务异常 [{} {}]：{}", request.getMethod(), request.getRequestURI(), e.getMessage());//记录哪里出问题，出什么问题
        return RespBean.error(e.getMessage());
    }

    /**
     * 参数异常：通常由非法入参引起，同样属于可预期情况。
     */
    @ExceptionHandler(IllegalArgumentException.class)//这是框架异常类型，参数异常
    public RespBean handleIllegalArgumentException(IllegalArgumentException e, HttpServletRequest request) {
        log.warn("参数异常 [{} {}]：{}", request.getMethod(), request.getRequestURI(), e.getMessage());
        return RespBean.error(e.getMessage());
    }

    /**
     * 兜底：其余所有异常都视为系统故障。记录完整堆栈方便排查，
     * 但对外只返回笼统提示，不暴露内部细节。
     */
    @ExceptionHandler(Exception.class)
    public RespBean handleException(Exception e, HttpServletRequest request) {
        log.error("系统异常 [{} {}]", request.getMethod(), request.getRequestURI(), e);
        return RespBean.error("服务器内部错误，请稍后再试");
    }
}
