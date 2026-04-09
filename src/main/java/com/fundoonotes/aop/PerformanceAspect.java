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
 * "@Around advice wraps around the target method execution.
 *  ProceedingJoinPoint.proceed() triggers the actual method."
 *
 * AOP Concept:
 * - @Around : most powerful advice - wraps completely around target method
 * - ProceedingJoinPoint : must call .proceed() to execute the real method
 * - If .proceed() is not called, the original method is skipped entirely
 *
 * Use cases from doc:
 * - Execution time measurement (performance monitoring)
 * - Logging, tracing, metrics
 * - Transaction management (Spring already does this with AOP internally)
 *
 * Warning from doc:
 * "Do not hide important business decisions inside aspects.
 *  Keep pointcuts clear and narrow."
 */
@Aspect
@Component
public class PerformanceAspect {

    private static final Logger log = LoggerFactory.getLogger(PerformanceAspect.class);

    // Threshold in ms - warn if method takes longer than this
    private static final long SLOW_METHOD_THRESHOLD_MS = 500;

    /**
     * @Around - measures execution time for every service method
     *
     * Flow:
     * 1. Record start time
     * 2. joinPoint.proceed() → executes the real service method
     * 3. Record end time
     * 4. Calculate duration and log
     * 5. Return the original result
     *
     * If the method throws, exception propagates naturally after logging.
     */
    @Around("execution(* com.fundoonotes.service..*(..))")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {

        String className  = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        long startTime = System.currentTimeMillis();

        // Execute the actual service method
        Object result = joinPoint.proceed();

        long endTime  = System.currentTimeMillis();
        long duration = endTime - startTime;

        // Log performance - WARN if slow, DEBUG if fast
        if (duration > SLOW_METHOD_THRESHOLD_MS) {
            log.warn("⚠ SLOW METHOD [{}.{}] → {} ms (threshold: {} ms)",
                    className, methodName, duration, SLOW_METHOD_THRESHOLD_MS);
        } else {
            log.debug("⏱ PERF [{}.{}] → {} ms",
                    className, methodName, duration);
        }

        return result;
    }

    /**
     * @Around on controller layer for request timing
     */
    @Around("execution(* com.fundoonotes.controller..*(..))")
    public Object measureControllerTime(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        long start  = System.currentTimeMillis();
        Object result = joinPoint.proceed();
        long end    = System.currentTimeMillis();

        log.info("⏱ REQUEST  [{}] → {} ms", methodName, (end - start));
        return result;
    }
}
