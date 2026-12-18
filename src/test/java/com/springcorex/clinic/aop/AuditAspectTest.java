package com.springcorex.clinic.aop;

import com.springcorex.clinic.audit.AuditEntry;
import com.springcorex.clinic.audit.AuditEntryRepository;
import com.springcorex.clinic.doctor.DoctorCreateRequest;
import com.springcorex.clinic.doctor.DoctorService;
import com.springcorex.clinic.web.ConflictException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

@SpringBootTest
class AuditAspectTest {

    @Autowired
    DoctorService doctorService;
    @Autowired
    AuditEntryRepository audits;

    @Test
    void successAndFailureBothAreAudited() {
        DoctorCreateRequest req = new DoctorCreateRequest(
                "Dr. Audit", "ENT", "audit.test@clinic.com", "Welcome@123");

        doctorService.create(req);
        assertThatThrownBy(() -> doctorService.create(req)).isInstanceOf(ConflictException.class);

        List<AuditEntry> all = audits.findAll();
        assertThat(all).anyMatch(a -> "DOCTOR_CREATE".equals(a.getAction())
                && "SUCCESS".equals(a.getOutcome()));
        assertThat(all).anyMatch(a -> "DOCTOR_CREATE".equals(a.getAction())
                && a.getOutcome().startsWith("FAILURE"));
    }
}
