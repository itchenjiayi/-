package org.javaboy.vhr.framework.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.javaboy.vhr.framework.annotation.Oplog;
import org.javaboy.vhr.framework.entity.Hr;
import org.javaboy.vhr.framework.service.IOplogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 操作日志切面：拦截所有贴了 {@link Oplog} 的方法，自动写 oplog 表。
 *
 * <p>两种异常必须分开对待（对应 11-14 的"两条铁律"）：
 * <ul>
 *   <li><b>业务异常</b>：被拦截方法抛出的，记录失败日志后必须 {@code throw} 重抛，
 *       否则会吞掉异常 → 事务已回滚、前端却收到成功（假成功）。</li>
 *   <li><b>日志自身异常</b>：本切面写日志时失败，属于外围设施故障，catch 后忽略（降级），
 *       绝不能因此影响主业务。</li>
 * </ul>
 *
 * <p>{@code @Order(1)} 让本切面位于事务切面外层：先进入日志、后进入事务；
 * 退出时先出事务（回滚/提交），再回到这里记录日志。
 */
@Aspect//告诉 Spring AOP「这是个切面类」
@Component//把类实例化成 Spring Bean
@Order(1)
public class OplogAspect {

    private static final Logger log = LoggerFactory.getLogger(OplogAspect.class);

    @Autowired
    IOplogService oplogService;

    @Around("@annotation(oplogAnno)")
    public Object around(ProceedingJoinPoint pjp, Oplog oplogAnno) throws Throwable {
        String action = oplogAnno.value();
        try {
            Object result = pjp.proceed();
            try {
                saveLog(action, true);
            } catch (Exception logEx) {
                log.warn("记录操作日志失败，已忽略：{}", logEx.getMessage());
            }
            return result;
        } catch (Throwable bizEx) {
            try {
                saveLog(action, false);
            } catch (Exception logEx) {
                // 日志自身异常：降级忽略，绝不外抛
                log.warn("记录操作日志失败，已忽略：{}", logEx.getMessage());
            }
            // 业务异常必须原样重抛，交给事务/全局异常处理器
            throw bizEx;
        }
    }

    private void saveLog(String action, boolean success) {
        org.javaboy.vhr.framework.entity.Oplog record = new org.javaboy.vhr.framework.entity.Oplog();
        record.setAddDate(LocalDate.now());
        record.setHrId(currentHrId());
        record.setOperate(action + (success ? "（成功）" : "（失败）"));
        oplogService.save(record);
    }

    /** 从 SecurityContextHolder 取当前登录操作员 id；未登录返回 null */
    private Integer currentHrId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Hr hr) {
            return hr.getId();
        }
        return null;
    }
}
