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
 * LoggingAspect - cross-cutting logging for all service methods
 *
 * Study note from doc:
 * "AOP lets you place repeated behavior in one central place instead of
 *  writing the same logic in many controllers and services."
 *
 * Cross-cutting concern: Logging belongs to every service method,
 * but writing log.info("entering method...") in EVERY method is
 * code duplication. AOP centralizes this here.
 *
 * Concepts used:
 * - @Aspect      : marks this class as an aspect
 * - @Pointcut    : defines WHICH methods to intercept
 * - @Before      : runs BEFORE the intercepted method
 * - @After       : runs AFTER the intercepted method (always)
 * - @AfterThrowing: runs only if the method throws an exception
 * - JoinPoint    : gives access to method name, args, class info
 *
 * Pointcut expression: execution(* com.fundoonotes.service..*(..))
 * - *           : any return type
 * - com.fundoonotes.service.. : service package and sub-packages
 * - *(..)       : any method with any arguments
 */
@Aspect
@Component
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    // ─── Pointcut Definitions ────────────────────────────────────────────────

    /**
     * Matches all methods in service package and sub-packages
     * Reusable pointcut - referenced by @Before, @After, @AfterThrowing
     */
    @Pointcut("execution(* com.fundoonotes.service..*(..))")
    public void serviceLayerPointcut() {}

    /**
     * Matches all methods in controller package
     */
    @Pointcut("execution(* com.fundoonotes.controller..*(..))")
    public void controllerLayerPointcut() {}

    // ─── @Before Advice ──────────────────────────────────────────────────────

    /**
     * Runs BEFORE every service method
     * Logs: class name, method name, and arguments passed
     */
    @Before("serviceLayerPointcut()")
    public void logBeforeServiceMethod(JoinPoint joinPoint) {
        String className  = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args     = joinPoint.getArgs();

        log.debug("[AOP BEFORE] {}.{}() called with args: {}",
                className, methodName, Arrays.toString(args));
    }

    /**
     * Runs BEFORE every controller method
     * Logs incoming API request method name
     */
    @Before("controllerLayerPointcut()")
    public void logBeforeControllerMethod(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        log.info("[AOP BEFORE] Controller method invoked: {}", methodName);
    }

    // ─── @After Advice ────────────────────────────────────────────────────────

    /**
     * Runs AFTER every service method (whether success or exception)
     * Logs method completion
     */
    @After("serviceLayerPointcut()")
    public void logAfterServiceMethod(JoinPoint joinPoint) {
        String className  = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        log.debug("[AOP AFTER] {}.{}() completed", className, methodName);
    }

    // ─── @AfterThrowing Advice ────────────────────────────────────────────────

    /**
     * Runs only when a service method throws an exception
     * Logs the exception class and message for centralized error visibility
     * Does NOT suppress the exception - it continues propagating normally
     */
    @AfterThrowing(pointcut = "serviceLayerPointcut()", throwing = "exception")
    public void logServiceException(JoinPoint joinPoint, Throwable exception) {
        String className  = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        log.error("[AOP EXCEPTION] {}.{}() threw: {} - Message: {}",
                className, methodName,
                exception.getClass().getSimpleName(),
                exception.getMessage());
    }
}
