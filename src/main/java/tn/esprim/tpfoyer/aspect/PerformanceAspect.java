package tn.esprim.tpfoyer.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class PerformanceAspect {

    @Around("execution(* tn.esprim.tpfoyer.services.*.ajouterReservation(..))")
    public Object mesurerTempsExecution(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.nanoTime();
        try {
            return pjp.proceed();   // exécute la vraie méthode
        } finally {
            long ms = (System.nanoTime() - start) / 1_000_000;
            log.info("Methode {} executee en {} ms", pjp.getSignature().getName(), ms);
        }
    }
}