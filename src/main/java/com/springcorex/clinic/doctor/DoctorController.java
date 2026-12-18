package com.springcorex.clinic.doctor;

import com.springcorex.clinic.doctor.DoctorCreateRequest;
import com.springcorex.clinic.doctor.DoctorService;
import com.springcorex.clinic.doctor.DoctorUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;


@RestController
@RequestMapping("/doctors")
public class DoctorController {

    private final DoctorService service;

    public DoctorController(DoctorService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<DoctorResponse> create(@Valid @RequestBody DoctorCreateRequest r) {
        DoctorResponse created = service.create(r);
        return ResponseEntity.created(URI.create("/doctors/" + created.id())).body(created);
    }

    @GetMapping
    public List<DoctorResponse> list(@RequestParam(required = false) String specialization) {
        return service.list(specialization);
    }

    @GetMapping("/{id}")
    public DoctorResponse get(@PathVariable Long id) { return service.get(id); }

    @PutMapping("/{id}")
    public DoctorResponse update(@PathVariable Long id, @Valid @RequestBody DoctorUpdateRequest r) {
        return service.update(id, r);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
