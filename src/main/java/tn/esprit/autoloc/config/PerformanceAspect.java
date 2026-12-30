package tn.esprit.autoloc.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * TP 02 — Mesure de performance
 * Mesure le temps d'exécution des méthodes de la couche service et signale celles dépassant 1000 ms.
 */
@Slf4j
@Aspect
@Component
public class PerformanceAspect {

    private static final long SEUIL_LENTEUR_MS = 1000L;

    @Around("execution(* tn.esprit.autoloc.service.*.*(..))")
    public Object profile(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();
        String className = pjp.getSignature().getDeclaringTypeName();
        String methodName = pjp.getSignature().getName();

        try {
            return pjp.proceed();
        } finally {
            long elapsedTime = System.currentTimeMillis() - start;
            if (elapsedTime > SEUIL_LENTEUR_MS) {
                log.warn("[AOP @Around] ALERTE PERFORMANCE : {}.{}() a mis {} ms (> {} ms)",
                        className, methodName, elapsedTime, SEUIL_LENTEUR_MS);
            } else {
                log.info("[AOP @Around] Temps d'exécution de {}.{}() : {} ms",
                        className, methodName, elapsedTime);
            }
        }
    }
}
