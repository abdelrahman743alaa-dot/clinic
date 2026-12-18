package com.clinic.web;

import com.clinic.service.AppointmentService;
import com.clinic.web.dto.AppointmentDto;
import com.clinic.web.dto.AppointmentRequest;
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
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService service;

    public AppointmentController(AppointmentService service) {
        this.service = service;
    }

    @GetMapping
    public List<AppointmentDto> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public AppointmentDto findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponseEntity<AppointmentDto> create(@Valid @RequestBody AppointmentRequest request) {
        AppointmentDto created = service.create(request);
        return ResponseEntity
                .created(URI.create("/api/appointments/" + created.id()))
                .body(created);
    }

    @PutMapping("/{id}")
    public AppointmentDto update(@PathVariable Long id, @Valid @RequestBody AppointmentRequest request) {
        return service.update(id, request);
    }

    @PutMapping("/{id}/cancel")
    public AppointmentDto cancel(@PathVariable Long id) {
        return service.cancel(id);
    }

    @PutMapping("/{id}/done")
    public AppointmentDto done(@PathVariable Long id) {
        return service.done(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
