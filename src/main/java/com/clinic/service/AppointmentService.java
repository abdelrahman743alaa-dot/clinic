package com.clinic.service;

import com.clinic.exception.ConflictException;
import com.clinic.exception.ResourceNotFoundException;
import com.clinic.model.Appointment;
import com.clinic.model.AppointmentStatus;
import com.clinic.model.Doctor;
import com.clinic.model.Patient;
import com.clinic.repository.AppointmentRepository;
import com.clinic.repository.DoctorRepository;
import com.clinic.repository.PatientRepository;
import com.clinic.web.dto.AppointmentDto;
import com.clinic.web.dto.AppointmentRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AppointmentService {

    private static final int MAX_PER_DAY = 8;
    private static final long NO_EXCLUDE = 0L;

    private final AppointmentRepository repository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    public AppointmentService(AppointmentRepository repository,
                              DoctorRepository doctorRepository,
                              PatientRepository patientRepository) {
        this.repository = repository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    public List<AppointmentDto> findAll() {
        return toDtos(repository.findAll());
    }

    public AppointmentDto findById(Long id) {
        return toDto(getAppointment(id));
    }

    public AppointmentDto create(AppointmentRequest request) {
        Doctor doctor = getDoctor(request.doctorId());
        Patient patient = getPatient(request.patientId());
        checkRules(doctor, patient, request.startsAt(), NO_EXCLUDE);
        Appointment appointment = new Appointment(doctor, patient, request.startsAt(), request.reason());
        return toDto(repository.save(appointment));
    }

    public AppointmentDto update(Long id, AppointmentRequest request) {
        Appointment appointment = getAppointment(id);
        Doctor doctor = getDoctor(request.doctorId());
        Patient patient = getPatient(request.patientId());
        checkRules(doctor, patient, request.startsAt(), id);
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        appointment.setStartsAt(request.startsAt());
        appointment.setReason(request.reason());
        return toDto(repository.save(appointment));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("appointment", id);
        }
        repository.deleteById(id);
    }

    public AppointmentDto cancel(Long id) {
        return changeStatus(id, AppointmentStatus.CANCELLED, "cancelled");
    }

    public AppointmentDto done(Long id) {
        return changeStatus(id, AppointmentStatus.DONE, "closed");
    }

    public List<AppointmentDto> findByDoctor(Long doctorId) {
        if (!doctorRepository.existsById(doctorId)) {
            throw new ResourceNotFoundException("doctor", doctorId);
        }
        return toDtos(repository.findByDoctorId(doctorId));
    }

    public List<AppointmentDto> findByPatient(Long patientId) {
        if (!patientRepository.existsById(patientId)) {
            throw new ResourceNotFoundException("patient", patientId);
        }
        return toDtos(repository.findByPatientId(patientId));
    }

    // rules 1, 2 and 3: doctor free, patient free, doctor under the daily limit
    private void checkRules(Doctor doctor, Patient patient, LocalDateTime startsAt, Long excludeId) {
        if (repository.doctorBusyAt(doctor.getId(), startsAt, excludeId)) {
            throw new ConflictException("doctor " + doctor.getId() + " already has an appointment at " + startsAt);
        }
        if (repository.patientBusyAt(patient.getId(), startsAt, excludeId)) {
            throw new ConflictException("patient " + patient.getId() + " already has an appointment at " + startsAt);
        }
        LocalDateTime dayStart = startsAt.toLocalDate().atStartOfDay();
        long countThatDay = repository.countDoctorAppointmentsBetween(
                doctor.getId(), dayStart, dayStart.plusDays(1), excludeId);
        if (countThatDay >= MAX_PER_DAY) {
            throw new ConflictException("doctor " + doctor.getId() + " already has "
                    + MAX_PER_DAY + " appointments on " + startsAt.toLocalDate());
        }
    }

    // rule 4: only BOOKED appointments can be cancelled or closed
    private AppointmentDto changeStatus(Long id, AppointmentStatus newStatus, String verb) {
        Appointment appointment = getAppointment(id);
        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new ConflictException("appointment " + id + " can't be " + verb
                    + " because its status is " + appointment.getStatus() + " (only BOOKED can be)");
        }
        appointment.setStatus(newStatus);
        return toDto(repository.save(appointment));
    }

    private Appointment getAppointment(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("appointment", id));
    }

    private Doctor getDoctor(Long id) {
        return doctorRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("doctor", id));
    }

    private Patient getPatient(Long id) {
        return patientRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("patient", id));
    }

    private List<AppointmentDto> toDtos(List<Appointment> appointments) {
        List<AppointmentDto> result = new ArrayList<>();
        for (Appointment appointment : appointments) {
            result.add(toDto(appointment));
        }
        return result;
    }

    private AppointmentDto toDto(Appointment a) {
        return new AppointmentDto(a.getId(),
                a.getDoctor().getId(), a.getDoctor().getName(),
                a.getPatient().getId(), a.getPatient().getName(),
                a.getStartsAt(), a.getReason(), a.getStatus());
    }
}
