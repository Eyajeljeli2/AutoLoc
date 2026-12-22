package tn.esprit.autoloc.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/**
 * Aspect de mesure de performance appliqué aux méthodes de la couche Service.
 * Utilise l'advice @Around pour mesurer précisément le temps d'exécution en millisecondes.
 */
@Slf4j
@Aspect
@Component
public class PerformanceAspect {

    @Pointcut("execution(* tn.esprit.autoloc.service.*.*(..))")
    public void serviceExecutionPointcut() {
        // Pointcut ciblant toutes les méthodes des classes du package tn.esprit.autoloc.service
    }

    @Around("serviceExecutionPointcut()")
    public Object profileServiceExecution(ProceedingJoinPoint pjp) throws Throwable {
        String className = pjp.getTarget().getClass().getSimpleName();
        String methodName = pjp.getSignature().getName();
        long startTime = System.currentTimeMillis();

        log.info("[AOP @Around] Démarrage chronomètre pour {}.{}()", className, methodName);
        try {
            return pjp.proceed();
        } finally {
            long elapsedTime = System.currentTimeMillis() - startTime;
            log.info("[AOP @Around] Temps d'exécution de {}.{}() : {} ms", className, methodName, elapsedTime);
        }
    }
}
