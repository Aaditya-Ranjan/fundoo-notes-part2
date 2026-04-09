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
 * "AOP lets you place repeated behavior in one central place instead of
 *  writing the same logic in many controllers and services."
 *
 * AOP Concepts:
 * - Aspect   : this class containing cross-cutting logic
 * - Pointcut : expression selecting which methods are targeted
 * - Advice   : the action (@Before, @After, @AfterThrowing)
 * - JoinPoint: represents the intercepted method call
 *
 * This aspect targets ALL methods in the service package.
 * Without AOP: log.info("method entry") in every service method
 * With AOP: write once here, applies everywhere automatically
 *
 * Pointcut: execution(* com.fundoonotes.service..*(..))
 * - *        : any return type
 * - ..service: service package and sub-packages
 * - *(..)    : any method with any parameters
 */
@Aspect
@Component
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    // ─── Pointcut Definitions ─────────────────────────────────────────────────

    /**
     * Pointcut: all methods in service package and sub-packages
     */
    @Pointcut("execution(* com.fundoonotes.service..*(..))")
    public void serviceLayerPointcut() {}

    /**
     * Pointcut: all methods in controller package
     */
    @Pointcut("execution(* com.fundoonotes.controller..*(..))")
    public void controllerLayerPointcut() {}

    /**
     * Pointcut: both service and controller layers
     */
    @Pointcut("serviceLayerPointcut() || controllerLayerPointcut()")
    public void applicationLayerPointcut() {}

    // ─── Before Advice ────────────────────────────────────────────────────────

    /**
     * @Before - runs BEFORE the target method executes
     * Logs method entry with class name, method name, and arguments
     */
    @Before("serviceLayerPointcut()")
    public void logBeforeMethod(JoinPoint joinPoint) {
        String className  = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args     = joinPoint.getArgs();

        log.debug("→ ENTERING  [{}.{}] | Args: {}",
                className, methodName, Arrays.toString(args));
    }

    // ─── After Advice ─────────────────────────────────────────────────────────

    /**
     * @After - runs AFTER the target method (whether success or exception)
     * Logs method exit - confirms execution completed
     */
    @After("serviceLayerPointcut()")
    public void logAfterMethod(JoinPoint joinPoint) {
        String className  = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        log.debug("← EXITING   [{}.{}]", className, methodName);
    }

    // ─── AfterThrowing Advice ─────────────────────────────────────────────────

    /**
     * @AfterThrowing - runs when the target method throws an exception
     * Centralizes exception logging without try-catch in every service
     * Logs class, method, exception type, and message
     */
    @AfterThrowing(pointcut = "serviceLayerPointcut()", throwing = "exception")
    public void logException(JoinPoint joinPoint, Throwable exception) {
        String className  = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        log.error("✗ EXCEPTION in [{}.{}] | Type: {} | Message: {}",
                className, methodName,
                exception.getClass().getSimpleName(),
                exception.getMessage());
    }
}
