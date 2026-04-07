package com.fundoonotes.aop;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * LoggingAspect - cross-cutting logging concern for all service methods
 *
 * Study note from doc:
 * "AOP lets you place repeated behavior in one central place
 *  instead of writing the same logic in many controllers and services."
 *
 * Concepts:
 * - Aspect    : this class containing cross-cutting logic
 * - Join point: every method call intercepted
 * - Pointcut  : expression selecting which methods to target
 * - Advice    : @Before, @After, @AfterThrowing actions
 * - Weaving   : Spring applies aspect via proxy at runtime
 *
 * Pointcut targets:
 * - allServiceMethods : every method in com.fundoonotes.service and sub-packages
 * - allControllerMethods : every method in com.fundoonotes.controller
 *
 * What gets logged:
 * - @Before    : method name + arguments on entry
 * - @After     : method name on exit (always, even if exception)
 * - @AfterThrowing : exception type + message on failure
 *
 * Study note: "AOP does not replace business logic.
 * It surrounds business logic with reusable supporting logic."
 */
@Aspect
@Component
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    // ─── Pointcut Definitions ─────────────────────────────────────────────────

    /**
     * Targets all methods in service.impl package (NoteServiceImpl, UserServiceImpl)
     */
    @Pointcut("execution(* com.fundoonotes.service.impl..*(..))")
    public void allServiceMethods() {}

    /**
     * Targets all methods in controller package
     */
    @Pointcut("execution(* com.fundoonotes.controller..*(..))")
    public void allControllerMethods() {}

    /**
     * Combined pointcut: services + controllers
     */
    @Pointcut("allServiceMethods() || allControllerMethods()")
    public void allApplicationMethods() {}

    // ─── @Before Advice ───────────────────────────────────────────────────────

    /**
     * Runs BEFORE every service method.
     * Logs: class name, method name, and arguments.
     * Helps trace which service method is called and with what data.
     */
    @Before("allServiceMethods()")
    public void logBeforeServiceMethod(JoinPoint joinPoint) {
        String className  = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args     = joinPoint.getArgs();

        log.debug("→ ENTERING [{}.{}] with args: {}",
                className, methodName, Arrays.toString(args));
    }

    /**
     * Runs BEFORE every controller method.
     * Logs incoming API request handling.
     */
    @Before("allControllerMethods()")
    public void logBeforeControllerMethod(JoinPoint joinPoint) {
        String className  = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        log.info("→ API REQUEST [{}.{}]", className, methodName);
    }

    // ─── @After Advice ────────────────────────────────────────────────────────

    /**
     * Runs AFTER every service method (success or failure).
     * Logs method exit - helps confirm the method completed.
     */
    @After("allServiceMethods()")
    public void logAfterServiceMethod(JoinPoint joinPoint) {
        String className  = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        log.debug("← EXITING  [{}.{}]", className, methodName);
    }

    /**
     * Runs AFTER every controller method (success or failure).
     */
    @After("allControllerMethods()")
    public void logAfterControllerMethod(JoinPoint joinPoint) {
        String className  = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        log.info("← API RESPONSE [{}.{}] completed", className, methodName);
    }

    // ─── @AfterThrowing Advice ────────────────────────────────────────────────

    /**
     * Runs ONLY when an exception is thrown from a service method.
     * Logs exception class and message for debugging.
     *
     * throwing = "ex" binds the exception to the 'ex' parameter.
     */
    @AfterThrowing(pointcut = "allServiceMethods()", throwing = "ex")
    public void logServiceException(JoinPoint joinPoint, Throwable ex) {
        String className  = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        log.error("✗ EXCEPTION in [{}.{}] → {}: {}",
                className, methodName,
                ex.getClass().getSimpleName(),
                ex.getMessage());
    }

    /**
     * Runs ONLY when an exception is thrown from a controller method.
     */
    @AfterThrowing(pointcut = "allControllerMethods()", throwing = "ex")
    public void logControllerException(JoinPoint joinPoint, Throwable ex) {
        String className  = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        log.error("✗ CONTROLLER EXCEPTION in [{}.{}] → {}: {}",
                className, methodName,
                ex.getClass().getSimpleName(),
                ex.getMessage());
    }
}
