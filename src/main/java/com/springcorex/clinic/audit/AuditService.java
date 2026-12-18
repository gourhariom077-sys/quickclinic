package com.springcorex.clinic.audit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
public class AuditService {

    private final AuditEntryRepository repo;
    private final Clock clock;

    public AuditService(final AuditEntryRepository repo, final Clock clock) {
        this.repo = repo;
        this.clock = clock;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(String action, String username, String outcome){
        AuditEntry e = new AuditEntry();
        e.setAction(action);
        e.setUsername(username);
        e.setOutcome(outcome);
        e.setAt(LocalDateTime.now(clock));
        repo.save(e);
    }
}
