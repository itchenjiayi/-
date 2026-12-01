package org.javaboy.vhr.framework.service.cache;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.javaboy.vhr.framework.entity.RespBean;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class DictionaryCacheAspect {

    private final DictionaryCacheService dictionaryCacheService;

    public DictionaryCacheAspect(DictionaryCacheService dictionaryCacheService) {
        this.dictionaryCacheService = dictionaryCacheService;
    }

    @Around("@annotation(org.javaboy.vhr.framework.service.cache.CachedDictionary)")
    public Object cached(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        CachedDictionary annotation = signature.getMethod().getAnnotation(CachedDictionary.class);
        return dictionaryCacheService.get(annotation.value(), RespBean.class, () -> {
            try {
                return (RespBean) joinPoint.proceed();
            } catch (RuntimeException e) {
                throw e;
            } catch (Throwable e) {
                throw new IllegalStateException(e);
            }
        });
    }

    @Around("@annotation(org.javaboy.vhr.framework.service.cache.EvictDictionary)")
    public Object evict(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        EvictDictionary annotation = signature.getMethod().getAnnotation(EvictDictionary.class);
        dictionaryCacheService.evict(annotation.value());
        return result;
    }

    @Around("@annotation(org.javaboy.vhr.framework.service.cache.EvictAllDictionaries)")
    public Object evictAll(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();
        if (result instanceof RespBean bean && Integer.valueOf(200).equals(bean.getStatus())) {
            dictionaryCacheService.evictAll();
        }
        return result;
    }
}
