package com.clinic.service;

import com.clinic.exception.ConflictException;
import com.clinic.exception.ResourceNotFoundException;
import com.clinic.model.Doctor;
import com.clinic.repository.AppointmentRepository;
import com.clinic.repository.DoctorRepository;
import com.clinic.web.dto.DoctorDto;
import com.clinic.web.dto.DoctorRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DoctorService {

    private final DoctorRepository repository;
    private final AppointmentRepository appointmentRepository;

    public DoctorService(DoctorRepository repository, AppointmentRepository appointmentRepository) {
        this.repository = repository;
        this.appointmentRepository = appointmentRepository;
    }

    public List<DoctorDto> findAll() {
        List<DoctorDto> result = new ArrayList<>();
        for (Doctor doctor : repository.findAll()) {
            result.add(toDto(doctor));
        }
        return result;
    }

    public DoctorDto findById(Long id) {
        return toDto(getDoctor(id));
    }

    public DoctorDto create(DoctorRequest request) {
        Doctor doctor = new Doctor(request.name(), request.specialty(), request.room());
        return toDto(repository.save(doctor));
    }

    public DoctorDto update(Long id, DoctorRequest request) {
        Doctor doctor = getDoctor(id);
        doctor.setName(request.name());
        doctor.setSpecialty(request.specialty());
        doctor.setRoom(request.room());
        return toDto(repository.save(doctor));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("doctor", id);
        }
        if (appointmentRepository.existsByDoctorId(id)) {
            throw new ConflictException("doctor " + id + " can't be deleted because he still has appointments");
        }
        repository.deleteById(id);
    }

    private Doctor getDoctor(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("doctor", id));
    }

    private DoctorDto toDto(Doctor doctor) {
        return new DoctorDto(doctor.getId(), doctor.getName(), doctor.getSpecialty(), doctor.getRoom());
    }
}
