package com.springcorex.clinic.config;

import com.springcorex.clinic.doctor.Doctor;
import com.springcorex.clinic.doctor.DoctorRepository;
import com.springcorex.clinic.patient.Patient;
import com.springcorex.clinic.patient.PatientRepository;
import com.springcorex.clinic.security.AppUser;
import com.springcorex.clinic.security.AppUserRepository;
import com.springcorex.clinic.security.Role;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
public class DataSeeder implements CommandLineRunner {

    private final AppUserRepository users;
    private final DoctorRepository doctors;
    private final PatientRepository patients;
    private final PasswordEncoder encoder;

    public DataSeeder(AppUserRepository users, DoctorRepository doctors, PatientRepository patients, PasswordEncoder encoder, PasswordEncoder encoder1) {
        this.users = users;
        this.doctors = doctors;
        this.patients = patients;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args)  {
        if(doctors.count() > 0) return;

        addDoctor("neha@clinic.com", "Dr. Neha", "Dermatology");
        addDoctor("amit@clinic.com", "Dr. Amit", "General physician");


        Patient ravi = new Patient();
        ravi.setUser(saveUser("ravi@gmail.com", Role.PATIENT));
        ravi.setName("Ravi");
        ravi.setPhone("9000000001");
        patients.save(ravi);


        Patient walkIn = new Patient();
        walkIn.setName("Sita (walk-in)");
        walkIn.setPhone("9000000002");
        patients.save(walkIn);
    }


    private AppUser saveUser(String email, Role role) {
        AppUser u = new AppUser();
        u.setEmail(email);
        u.setPassword(encoder.encode("change your password"));
        u.setRole(role);
        u.setEnabled(true);
        return users.save(u);
    }


    private void addDoctor(String email, String name, String specialization) {
        Doctor d = new Doctor();
        d.setUser(saveUser(email, Role.DOCTOR));
        d.setName(name);
        d.setSpecialization(specialization);
        doctors.save(d);
    }
}
