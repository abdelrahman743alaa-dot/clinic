package com.clinic.service;

import com.clinic.exception.ConflictException;
import com.clinic.exception.ResourceNotFoundException;
import com.clinic.model.Patient;
import com.clinic.repository.AppointmentRepository;
import com.clinic.repository.PatientRepository;
import com.clinic.web.dto.PatientDto;
import com.clinic.web.dto.PatientRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

@Service
public class PatientService {

    private final PatientRepository repository;
    private final AppointmentRepository appointmentRepository;

    public PatientService(PatientRepository repository, AppointmentRepository appointmentRepository) {
        this.repository = repository;
        this.appointmentRepository = appointmentRepository;
    }

    public List<PatientDto> findAll() {
        List<PatientDto> result = new ArrayList<>();
        for (Patient patient : repository.findAll()) {
            result.add(toDto(patient));
        }
        return result;
    }

    public PatientDto findById(Long id) {
        return toDto(getPatient(id));
    }

    public PatientDto create(PatientRequest request) {
        if (repository.existsByPhone(request.phone())) {
            throw new ConflictException("a patient with the phone '" + request.phone() + "' already exists");
        }
        Patient patient = new Patient(request.name(), request.phone(), request.birthDate());
        return toDto(repository.save(patient));
    }

    public PatientDto update(Long id, PatientRequest request) {
        Patient patient = getPatient(id);
        if (!patient.getPhone().equals(request.phone()) && repository.existsByPhone(request.phone())) {
            throw new ConflictException("a patient with the phone '" + request.phone() + "' already exists");
        }
        patient.setName(request.name());
        patient.setPhone(request.phone());
        patient.setBirthDate(request.birthDate());
        return toDto(repository.save(patient));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("patient", id);
        }
        if (appointmentRepository.existsByPatientId(id)) {
            throw new ConflictException("patient " + id + " can't be deleted because he still has appointments");
        }
        repository.deleteById(id);
    }

    private Patient getPatient(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("patient", id));
    }

    private PatientDto toDto(Patient patient) {
        int age = Period.between(patient.getBirthDate(), LocalDate.now()).getYears();
        return new PatientDto(patient.getId(), patient.getName(), patient.getPhone(), patient.getBirthDate(), age);
    }
}
