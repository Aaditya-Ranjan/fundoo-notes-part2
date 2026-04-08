package com.fundoonotes.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * PerformanceAspect - measures execution time of all service methods
 *
 * Study note from doc:
 * "@Around('execution(* com.example.fundoonotes.service..*(..))')
 *  public Object measureTime(ProceedingJoinPoint joinPoint) throws Throwable {
 *    long start = System.currentTimeMillis();
 *    Object result = joinPoint.proceed();
 *    long end = System.currentTimeMillis();
 *    System.out.println(joinPoint.getSignature() + ' took ' + (end - start) + ' ms');
 *    return result;
 *  }"
 *
 * @Around is the most powerful advice type:
 * - Wraps the entire method execution
 * - Controls WHEN the method actually runs (joinPoint.proceed())
 * - Can modify return value or suppress exceptions
 * - joinPoint.proceed() must be called to actually run the target method
 *
 * Use case: identify slow methods in Fundoo Notes for performance optimization
 * - Methods taking > 500ms are logged as WARN
 * - Methods taking > 1000ms are logged as ERROR
 * - Normal methods logged as DEBUG
 */
@Aspect
@Component
public class PerformanceAspect {

    private static final Logger log = LoggerFactory.getLogger(PerformanceAspect.class);

    private static final long WARN_THRESHOLD_MS  = 500L;
    private static final long ERROR_THRESHOLD_MS = 1000L;

    /**
     * @Around wraps every service method
     * Records start time -> calls actual method -> records end time -> logs difference
     */
    @Around("execution(* com.fundoonotes.service..*(..))")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {

        long startTime = System.currentTimeMillis();

        // Execute the actual target method
        Object result = joinPoint.proceed();

        long endTime       = System.currentTimeMillis();
        long executionTime = endTime - startTime;

        String methodSignature = joinPoint.getSignature().toShortString();

        // Log at different levels based on execution time thresholds
        if (executionTime > ERROR_THRESHOLD_MS) {
            log.error("[PERF] SLOW: {} took {}ms (> {}ms threshold)",
                    methodSignature, executionTime, ERROR_THRESHOLD_MS);
        } else if (executionTime > WARN_THRESHOLD_MS) {
            log.warn("[PERF] WARN: {} took {}ms (> {}ms threshold)",
                    methodSignature, executionTime, WARN_THRESHOLD_MS);
        } else {
            log.debug("[PERF] OK: {} took {}ms", methodSignature, executionTime);
        }

        return result;
    }
}
