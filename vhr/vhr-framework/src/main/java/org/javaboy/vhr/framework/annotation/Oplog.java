package org.javaboy.vhr.framework.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作日志注解。
 *
 * <p>贴在需要记录操作日志的方法上（一般是 Service 的写操作方法），
 * 由 {@code OplogAspect} 拦截，方法执行成功/失败都会落一条 oplog 记录。
 *
 * <p>{@link #value()} 写操作描述，例如 {@code @Oplog("删除员工")}。
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Oplog {

    /** 操作描述 */
    String value() default "";
}
