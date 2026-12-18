package com.clinic.web;

import com.clinic.service.AppointmentService;
import com.clinic.service.DoctorService;
import com.clinic.web.dto.AppointmentDto;
import com.clinic.web.dto.DoctorDto;
import com.clinic.web.dto.DoctorRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorService service;
    private final AppointmentService appointmentService;

    public DoctorController(DoctorService service, AppointmentService appointmentService) {
        this.service = service;
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public List<DoctorDto> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public DoctorDto findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/{id}/appointments")
    public List<AppointmentDto> findAppointments(@PathVariable Long id) {
        return appointmentService.findByDoctor(id);
    }

    @PostMapping
    public ResponseEntity<DoctorDto> create(@Valid @RequestBody DoctorRequest request) {
        DoctorDto created = service.create(request);
        return ResponseEntity
                .created(URI.create("/api/doctors/" + created.id()))
                .body(created);
    }

    @PutMapping("/{id}")
    public DoctorDto update(@PathVariable Long id, @Valid @RequestBody DoctorRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
