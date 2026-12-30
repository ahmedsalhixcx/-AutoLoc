package tn.esprit.autoloc.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * TP 01 — Aspect de journalisation (Logs)
 * Intercepte toutes les méthodes de la couche service (tn.esprit.autoloc.service).
 */
@Slf4j
@Aspect
@Component
public class LoggingAspect {

    @Before("execution(* tn.esprit.autoloc.service.*.*(..))")
    public void logMethodEntry(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getSignature().getDeclaringTypeName();
        Object[] args = joinPoint.getArgs();
        log.info("[AOP @Before] Entrée dans {}.{}() | Paramètres : {}",
                className, methodName, Arrays.toString(args));
    }

    @AfterReturning(
            pointcut = "execution(* tn.esprit.autoloc.service.*.*(..))",
            returning = "result"
    )
    public void logMethodReturning(JoinPoint joinPoint, Object result) {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getSignature().getDeclaringTypeName();
        log.info("[AOP @AfterReturning] Retour normal de {}.{}() | Résultat : {}",
                className, methodName, result);
    }

    @After("execution(* tn.esprit.autoloc.service.*.*(..))")
    public void logMethodExit(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getSignature().getDeclaringTypeName();
        log.info("[AOP @After] Fin d'exécution de {}.{}()", className, methodName);
    }
}
