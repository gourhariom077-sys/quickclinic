package com.springcorex.clinic.aop;


import com.springcorex.clinic.audit.AuditService;
import com.springcorex.clinic.security.CurrentUser;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class AuditAspect {

    private static final Logger log = LoggerFactory.getLogger(AuditAspect.class);
    private final AuditService auditService;

    public AuditAspect(AuditService auditService) {
        this.auditService = auditService;
    }

    @Around("@annotation(audited)")
    public Object audit(ProceedingJoinPoint pjp, Audited audited) throws Throwable {
        try{
            Object result = pjp.proceed();
            save(audited.value(), "SUCCESS");
            return result;
        } catch (Throwable ex){
            save(audited.value(), "FAILURE: " + ex.getClass().getSimpleName());
            throw ex;
        }
    }

    private void save(String action, String outcome){
        try {
        auditService.record(action, CurrentUser.name(), outcome);
        }catch (Exception e){
            log.error("Could not write audit entry for { }", action, e);
        }
    }
}

