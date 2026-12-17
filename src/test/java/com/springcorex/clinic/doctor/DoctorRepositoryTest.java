package com.springcorex.clinic.doctor;

import com.springcorex.clinic.security.AppUser;
import com.springcorex.clinic.security.AppUserRepository;
import com.springcorex.clinic.security.Role;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.MatcherAssert.assertThat;

@DataJpaTest
public class DoctorRepositoryTest {

    @Autowired DoctorRepository doctors;
    @Autowired
    AppUserRepository users;
    @Autowired
    EntityManager em;

    @Test
    void deleteHidesDoctorButKeepsRow() {
        AppUser u = new AppUser();
        u.setEmail("t@t.com"); u.setPassword("x"); u.setRole(Role.DOCTOR); u.setEnabled(true);
        users.save(u);

        Doctor d = new Doctor();
        d.setUser(u); d.setName("Dr. Test"); d.setSpecialization("GP");
        Long id = doctors.save(d).getId();

        doctors.deleteById(id);
        em.flush();
        em.clear();

        assertThat(doctors.findById(id)).isEmpty();
        Number rows = (Number) em.createNativeQuery("select count(*) from doctor where id = :id")
                .setParameter("id", id).getSingleResult();
        assertThat(rows.longValue()).isEqualTo(1);
    }


}
