package com.example.massageapp.config;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.stream.Collectors;

@Aspect
@Component
public class LoggingAspect {

    @Around("(execution(* com.example.massageapp..*Controller.*(..)) || execution(* com.example.massageapp..*Service.*(..))) && !execution(* com.example.massageapp.security.JwtService.*(..))")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        Logger logger = LoggerFactory.getLogger(joinPoint.getTarget().getClass());
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String methodName = signature.getName();
        String className = signature.getDeclaringType().getSimpleName();

        if (logger.isDebugEnabled()) {
            logger.debug("-> {}.{} args={}", className, methodName, formatArguments(joinPoint.getArgs()));
        }

        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            long elapsed = System.currentTimeMillis() - start;
            if (logger.isDebugEnabled()) {
                logger.debug("<- {}.{} completed in {} ms result={}", className, methodName, elapsed, summarize(result));
            } else if (logger.isInfoEnabled()) {
                logger.info("{}.{}, completed in {} ms", className, methodName, elapsed);
            }
            return result;
        } catch (Throwable ex) {
            long elapsed = System.currentTimeMillis() - start;
            logger.error("xx {}.{} failed in {} ms: {}", className, methodName, elapsed, ex.getMessage(), ex);
            throw ex;
        }
    }

    private String formatArguments(Object[] args) {
        return Arrays.stream(args)
                .map(this::summarize)
                .collect(Collectors.joining(", ", "[", "]"));
    }

    private String summarize(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof String text) {
            return text.length() > 120 ? text.substring(0, 120) + "..." : text;
        }
        String rendered = value.toString();
        return rendered.length() > 160 ? rendered.substring(0, 160) + "..." : rendered;
    }
}
