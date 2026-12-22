package tn.esprit.autoloc.aspect;

import java.util.Arrays;
import java.util.Collection;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/**
 * Aspect de journalisation appliqué à toutes les méthodes de la couche Service.
 * Met en œuvre les advices @Before, @After, @AfterReturning et @AfterThrowing.
 */
@Slf4j
@Aspect
@Component
public class LoggingAspect {

    @Pointcut("execution(* tn.esprit.autoloc.service.*.*(..))")
    public void serviceLayerPointcut() {
        // Pointcut ciblant toutes les méthodes des classes du package tn.esprit.autoloc.service
    }

    @Before("serviceLayerPointcut()")
    public void logBeforeMethod(JoinPoint joinPoint) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        String args = Arrays.toString(joinPoint.getArgs());
        log.info("[AOP @Before] Entrée dans {}.{}() | Arguments : {}", className, methodName, args);
    }

    @After("serviceLayerPointcut()")
    public void logAfterMethod(JoinPoint joinPoint) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        log.info("[AOP @After] Fin d'exécution de {}.{}()", className, methodName);
    }

    @AfterReturning(pointcut = "serviceLayerPointcut()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        String formattedResult = formatResult(result);
        log.info("[AOP @AfterReturning] Succès de {}.{}() | Retour : {}", className, methodName, formattedResult);
    }

    @AfterThrowing(pointcut = "serviceLayerPointcut()", throwing = "exception")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable exception) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        log.error("[AOP @AfterThrowing] Exception dans {}.{}() | Type : {} | Message : {}",
                className, methodName, exception.getClass().getSimpleName(), exception.getMessage());
    }

    private String formatResult(Object result) {
        if (result == null) {
            return "null (ou void)";
        }
        if (result instanceof Collection<?> collection) {
            return result.getClass().getSimpleName() + "(taille=" + collection.size() + ")";
        }
        return result.getClass().getSimpleName();
    }
}
