package aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {
    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    /** Pointcut: every public method of every class in the controller package. */
    @Pointcut("execution(public * controller..*(..))")
    public void controllerMethods() {}

    /** Pointcut: every public method of every class in the service package. */
    @Pointcut("execution(public * service..*(..))")
    public void serviceMethods() {}

    /** @Around: logs the controller call and measures its execution time. */
    @Around("controllerMethods()")
    public Object timeController(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();
        try {
            return pjp.proceed();
        } finally {
            log.info("[TIMING] {}.{}() took {} ms", pjp.getSignature().getDeclaringType().getSimpleName(),
                    pjp.getSignature().getName(), System.currentTimeMillis() - start);
        }
    }

    /** @AfterThrowing: logs any exception thrown from the service layer. */
    @AfterThrowing(pointcut = "serviceMethods()", throwing = "ex")
    public void logServiceError(JoinPoint jp, Throwable ex) {
        log.warn("[ERROR] {}() failed: {}", jp.getSignature().getName(), ex.getMessage());
    }
}
