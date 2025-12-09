package com.yupi.yuaiagent.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/**
 * 工具调用日志切面，统一记录工具调用的日志信息
 */
@Aspect
@Component
@Slf4j
public class ToolLoggingAspect {

    /**
     * 定义切点：所有被 @Tool 注解标记的方法
     */
    @Pointcut("@annotation(org.springframework.ai.tool.annotation.Tool)")
    public void toolMethodPointcut() {
    }

    /**
     * 环绕通知：记录工具调用的开始、结束和执行时间
     * 
     * @param joinPoint 连接点
     * @return 方法执行结果
     * @throws Throwable 异常
     */
    @Around("toolMethodPointcut()")
    public Object aroundToolMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        String toolName = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        // 记录工具调用开始
        log.info("Tool '{}' method '{}' started with args: {}", toolName, methodName, args);

        long startTime = System.currentTimeMillis();
        try {
            // 执行目标方法
            Object result = joinPoint.proceed();

            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;

            // 记录工具调用成功
            log.info("Tool '{}' method '{}' completed in {} ms with result: {}",
                    toolName, methodName, executionTime, result);

            return result;
        } catch (Throwable e) {
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;

            // 记录工具调用异常
            log.error("Tool '{}' method '{}' failed in {} ms with exception: {}",
                    toolName, methodName, executionTime, e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 异常通知：记录工具调用的异常信息
     * 
     * @param joinPoint 连接点
     * @param exception 异常
     */
    @AfterThrowing(pointcut = "toolMethodPointcut()", throwing = "exception")
    public void afterThrowingToolMethod(JoinPoint joinPoint, Exception exception) {
        String toolName = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        // 额外记录异常信息（可选）
        log.error("Tool '{}' method '{}' threw exception: {}",
                toolName, methodName, exception.getMessage());
    }
}
