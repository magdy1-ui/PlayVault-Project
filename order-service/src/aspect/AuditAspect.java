package aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/** NFR-06: Audit every cart, order, discount, and delivery transition (who changed what and when). */
@Aspect
@Component
public class AuditAspect {

    private static final Logger log = LoggerFactory.getLogger("AUDIT");
    private static final String SYSTEM_USER = "system";
    private static final String SYSTEM_ROLE = "SYSTEM";

    @AfterReturning("execution(public * service..*.add*(..)) || execution(public * service..*.create*(..)) || execution(public * service..*.update*(..)) || execution(public * service..*.change*(..)) || execution(public * service..*.set*(..)) || execution(public * service..*.delete*(..)) || execution(public * service..*.reserve*(..)) || execution(public * service..*.release*(..)) || execution(public * service..*.confirm*(..)) || execution(public * service..*.cancel*(..)) || execution(public * service..*.claim*(..)) || execution(public * service..*.deliver*(..)) || execution(public * service..*.apply*(..))")
    public void audit(JoinPoint joinPoint) {
        String userId = resolveUserId();
        String role = resolveUserRole();
        String serviceClass = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        String target = resolveTargetSummary(joinPoint.getArgs());
        log.info("[AUDIT] userId={} role={} action={}.{} target={} at={}",
                userId, role, serviceClass, methodName, target, LocalDateTime.now());
    }

    private String resolveUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return SYSTEM_USER;
        }
        return auth.getName();
    }

    private String resolveUserRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getAuthorities() == null || auth.getAuthorities().isEmpty()) {
            return SYSTEM_ROLE;
        }
        return auth.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
    }

    private String resolveTargetSummary(Object[] args) {
        if (args == null || args.length == 0) {
            return "none";
        }
        Object first = args[0];
        if (first instanceof Number || first instanceof Boolean) {
            return "id=" + first;
        }
        if (first instanceof String str && !str.contains("@") && str.length() <= 32) {
            return "ref=" + str;
        }
        return first == null ? "null" : first.getClass().getSimpleName();
    }
}
