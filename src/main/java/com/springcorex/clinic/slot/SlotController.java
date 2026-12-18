package com.springcorex.clinic.slot;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/doctors/{doctorId}/slots")
public class SlotController {

    private final SlotService service;

    public SlotController(SlotService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<SlotResponse> publish(@PathVariable Long doctorId, @Valid @RequestBody SlotRequest r) {
        SlotResponse s = service.publish(doctorId, r);
        return ResponseEntity
                .created(URI.create("/doctors/" + doctorId + "/slots/" + s.id()))
                .body(s);
    }

    @GetMapping
    public List<SlotResponse> day(@PathVariable Long doctorId,
                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.listForDay(doctorId, date);
    }
}
