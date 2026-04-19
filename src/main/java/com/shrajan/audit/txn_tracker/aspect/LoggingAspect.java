package com.shrajan.audit.txn_tracker.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;


@Aspect
@Component
public class LoggingAspect {

    public static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    @Pointcut("execution(* com.shrajan.audit.txn_tracker.controller..*(..))")
    public void controllerMethods(){

    }

    @Around("controllerMethods()")
    public Object logMethodExecution(ProceedingJoinPoint joinPoint) throws Throwable {

           String signature = joinPoint.getSignature().toShortString();
           Object[] args = joinPoint.getArgs();
           long startTime = System.currentTimeMillis();

        logger.info("[Method Started] {} called with arguments: {}", signature, Arrays.toString(args));

           try{
               Object result = joinPoint.proceed();
               long executionTime = System.currentTimeMillis() - startTime;
               logger.info("[Method Ended] {} returned: {} in {} ms", signature, result, executionTime);

               return result;
           } catch (Exception e) {
               long executionTime = System.currentTimeMillis() - startTime;
               logger.error("[Method Failed] {} threw exception: {} in {} ms", signature, e.getMessage(), executionTime);
               throw e;
           }
    }
}
