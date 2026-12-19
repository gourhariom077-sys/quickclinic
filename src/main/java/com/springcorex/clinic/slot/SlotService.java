package com.springcorex.clinic.slot;

import com.springcorex.clinic.aop.Audited;
import com.springcorex.clinic.aop.LogExecutionTime;
import com.springcorex.clinic.doctor.Doctor;
import com.springcorex.clinic.doctor.DoctorService;
import com.springcorex.clinic.web.BadRequestException;
import com.springcorex.clinic.web.ConflictException;
import com.springcorex.clinic.web.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class SlotService {

    private final SlotRepository slots;
    private final DoctorService doctorService;

    public SlotService(SlotRepository slots, DoctorService doctorService) {
        this.slots = slots;
        this.doctorService = doctorService;
    }

    @Audited("SLOT_PUBLISH")
    @Transactional
    public SlotResponse publish(Long doctorId, SlotRequest request) {

        if (!request.endTime().isAfter(request.startTime())) {
            throw new BadRequestException("End time must be after start time");
        }

        Doctor doctor = doctorService.find(doctorId);
        if (slots.existsByDoctorIdAndStartTimeLessThanAndEndTimeGreaterThan(doctorId, request.endTime(), request.startTime())) {
            throw new ConflictException("Slot overlaps an existing slot");
        }

        Slot s = new Slot();
        s.setDoctor(doctor);
        s.setStartTime(request.startTime());
        s.setEndTime(request.endTime());
        return toResponse(slots.save(s));
    }

    @LogExecutionTime
    @Transactional(readOnly = true)
    public PageResponse<SlotResponse> searchFree(Long doctorId, LocalDate date, int page, int size) {
        doctorService.find(doctorId);
        Pageable pageable = PageRequest.of(
                Math.max(page, 0), Math.min(Math.max(size, 1), 50), Sort.by("startTime"));
        Page<Slot> result = slots.findByDay(
                doctorId, SlotStatus.FREE, date.atStartOfDay(), date.plusDays(1).atStartOfDay(), pageable);
        return PageResponse.of(result.map(SlotResponse::from));
    }

    private SlotResponse toResponse(Slot s) {
        return new SlotResponse(s.getId(), s.getStartTime(), s.getEndTime(), s.getStatus());
    }
}




