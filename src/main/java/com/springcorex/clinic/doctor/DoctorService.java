package com.springcorex.clinic.doctor;

import com.springcorex.clinic.aop.Audited;
import com.springcorex.clinic.aop.LogExecutionTime;
import com.springcorex.clinic.doctor.Doctor;
import com.springcorex.clinic.doctor.DoctorCreateRequest;
import com.springcorex.clinic.doctor.DoctorRepository;
import com.springcorex.clinic.doctor.DoctorUpdateRequest;
import com.springcorex.clinic.security.AppUser;
import com.springcorex.clinic.security.AppUserRepository;
import com.springcorex.clinic.security.Role;
import com.springcorex.clinic.web.ConflictException;
import com.springcorex.clinic.web.NotFoundException;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class DoctorService {

    private final DoctorRepository doctors;
    private final AppUserRepository users;
    private final PasswordEncoder encoder;

    public DoctorService(DoctorRepository doctors, AppUserRepository users, PasswordEncoder encoder) {
        this.doctors = doctors;
        this.users = users;
        this.encoder = encoder;
    }
    @Audited("DOCTOR_CREATE")
    @Transactional
    public DoctorResponse create(DoctorCreateRequest r) {
        if (users.findByEmail(r.email()).isPresent()) {
            throw new ConflictException("Email already registered: " + r.email());
        }
        AppUser u = new AppUser();
        u.setEmail(r.email());
        u.setPassword(encoder.encode(r.password()));
        u.setRole(Role.DOCTOR);
        u.setEnabled(true);
        users.save(u);

        Doctor d = new Doctor();
        d.setUser(u);
        d.setName(r.name());
        d.setSpecialization(r.specialization());
        return toResponse(doctors.save(d));
    }

    @LogExecutionTime
    @Transactional(readOnly = true)
    public List<DoctorResponse> list(String specialization) {
        List<Doctor> found = (specialization == null || specialization.isBlank())
                ? doctors.findAll()
                : doctors.findBySpecializationIgnoreCase(specialization);
        return found.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DoctorResponse get(Long id) { return toResponse(find(id)); }

    @Audited("DOCTOR_UPDATE")
    @Transactional
    public DoctorResponse update(Long id, DoctorUpdateRequest r) {
        Doctor d = find(id);
        d.setName(r.name());
        d.setSpecialization(r.specialization());
        return toResponse(d);          // transaction खत्म होते ही बदलाव अपने आप save
    }

    @Audited("DOCTOR_DELETE")
    @Transactional
    public void delete(Long id) {
        Doctor d = find(id);
        d.getUser().setEnabled(false); // login बंद
        doctors.delete(d);             // soft delete: deleted = true
    }

    public Doctor find(Long id) {
        return doctors.findById(id)
                .orElseThrow(() -> new NotFoundException("Doctor " + id + " not found"));
    }

    private DoctorResponse toResponse(Doctor d) {
        return new DoctorResponse(d.getId(), d.getName(), d.getSpecialization());
    }
}