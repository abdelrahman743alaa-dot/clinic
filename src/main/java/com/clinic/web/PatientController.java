package com.clinic.web;

import com.clinic.service.AppointmentService;
import com.clinic.service.PatientService;
import com.clinic.web.dto.AppointmentDto;
import com.clinic.web.dto.PatientDto;
import com.clinic.web.dto.PatientRequest;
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
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService service;
    private final AppointmentService appointmentService;

    public PatientController(PatientService service, AppointmentService appointmentService) {
        this.service = service;
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public List<PatientDto> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public PatientDto findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/{id}/appointments")
    public List<AppointmentDto> findAppointments(@PathVariable Long id) {
        return appointmentService.findByPatient(id);
    }

    @PostMapping
    public ResponseEntity<PatientDto> create(@Valid @RequestBody PatientRequest request) {
        PatientDto created = service.create(request);
        return ResponseEntity
                .created(URI.create("/api/patients/" + created.id()))
                .body(created);
    }

    @PutMapping("/{id}")
    public PatientDto update(@PathVariable Long id, @Valid @RequestBody PatientRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
