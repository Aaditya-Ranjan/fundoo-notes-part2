package com.fundoonotes.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * PerformanceAspect - measures execution time of service methods
 *
 * Study note from doc:
 * "@Around('execution(* com.example.fundoonotes.service..*(..))')
 *  public Object measureTime(ProceedingJoinPoint joinPoint) throws Throwable {
 *      long start = System.currentTimeMillis();
 *      Object result = joinPoint.proceed();
 *      long end = System.currentTimeMillis();
 *      System.out.println(joinPoint.getSignature() + ' took ' + (end - start) + ' ms');
 *      return result;
 *  }"
 *
 * @Around is the most powerful advice type:
 * - Wraps the entire method execution
 * - joinPoint.proceed() = execute the actual method
 * - Code before proceed() = runs before the method
 * - Code after proceed()  = runs after the method
 * - Can modify arguments and return values
 * - Must return the result of joinPoint.proceed()
 *
 * Thresholds:
 * - < 100ms  : DEBUG level (normal)
 * - 100-500ms : WARN level (slow - investigate)
 * - > 500ms  : ERROR level (very slow - performance issue)
 */
@Aspect
@Component
public class PerformanceAspect {

    private static final Logger log = LoggerFactory.getLogger(PerformanceAspect.class);

    private static final long WARN_THRESHOLD_MS  = 100;
    private static final long ERROR_THRESHOLD_MS = 500;

    /**
     * Pointcut: all methods in service.impl package
     */
    @Pointcut("execution(* com.fundoonotes.service.impl..*(..))")
    public void serviceLayerMethods() {}

    /**
     * @Around advice - wraps each service method to measure execution time
     *
     * ProceedingJoinPoint extends JoinPoint and adds proceed() method.
     * proceed() MUST be called to execute the actual target method.
     * The return value of proceed() MUST be returned from this advice.
     */
    @Around("serviceLayerMethods()")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {

        String className  = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        String fullMethod = className + "." + methodName + "()";

        long startTime = System.currentTimeMillis();

        Object result;
        try {
            // Execute the actual service method
            result = joinPoint.proceed();
        } catch (Throwable ex) {
            // If method throws, still record time and re-throw
            long errorTime = System.currentTimeMillis() - startTime;
            log.error("⚡ PERF [{}] FAILED after {}ms → {}",
                    fullMethod, errorTime, ex.getMessage());
            throw ex;
        }

        long executionTime = System.currentTimeMillis() - startTime;

        // Log based on threshold - helps identify slow methods
        if (executionTime > ERROR_THRESHOLD_MS) {
            log.error("⚡ PERF [{}] → {}ms [VERY SLOW - needs optimization!]",
                    fullMethod, executionTime);

        } else if (executionTime > WARN_THRESHOLD_MS) {
            log.warn("⚡ PERF [{}] → {}ms [SLOW - monitor this]",
                    fullMethod, executionTime);

        } else {
            log.debug("⚡ PERF [{}] → {}ms [OK]",
                    fullMethod, executionTime);
        }

        return result;
    }
}
