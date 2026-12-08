package com.example.fama.redis;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class DistributedLockAspect {

    private final RedissonClient redissonClient;

    @Around("@annotation(com.example.fama.redis.DistributedLock)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        DistributedLock distributedLock = method.getAnnotation(DistributedLock.class);

        // get userId from SecurityContext
        String userId = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        String lockKey = "lock:" + distributedLock.key() + ":" + userId;
        log.debug("Acquiring lock key={}", lockKey);

        RLock lock = redissonClient.getLock(lockKey);

        try {
            boolean acquired = lock.tryLock(
                    distributedLock.waitSeconds(),
                    distributedLock.leaseSeconds(),
                    TimeUnit.SECONDS
            );

            if (!acquired) {
                log.warn("Could not acquire lock key={}", lockKey);
                throw new RuntimeException(
                        "Request already processing. Please wait.");
            }

            log.debug("Lock acquired key={}", lockKey);
            return joinPoint.proceed();

        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.debug("Lock released key={}", lockKey);
            }
        }
    }
}