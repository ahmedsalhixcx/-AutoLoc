package tn.esprit.autoloc.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * TP 03 — Gestion centralisée des exceptions
 * Intercepte toutes les exceptions déclenchées par les méthodes de la couche service.
 */
@Slf4j
@Aspect
@Component
public class ExceptionHandlingAspect {

    @AfterThrowing(
            pointcut = "execution(* tn.esprit.autoloc.service.*.*(..))",
            throwing = "ex"
    )
    public void logException(JoinPoint joinPoint, Exception ex) {
        String className = joinPoint.getSignature().getDeclaringTypeName();
        String methodName = joinPoint.getSignature().getName();
        log.error("[AOP @AfterThrowing] Exception dans {}.{}() | Type : {} | Message : {}",
                className, methodName, ex.getClass().getSimpleName(), ex.getMessage());
    }
}
