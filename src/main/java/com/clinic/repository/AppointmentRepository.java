package com.clinic.repository;

import com.clinic.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    boolean existsByDoctorId(Long doctorId);

    boolean existsByPatientId(Long patientId);

    List<Appointment> findByDoctorId(Long doctorId);

    List<Appointment> findByPatientId(Long patientId);

    // cancelled appointments free the slot, so they are ignored by the rules.
    // excludeId = the appointment being updated (pass 0 when creating).

    @Query("""
            select count(a) > 0 from Appointment a
            where a.doctor.id = :doctorId and a.startsAt = :startsAt
              and a.status <> com.clinic.model.AppointmentStatus.CANCELLED
              and a.id <> :excludeId
            """)
    boolean doctorBusyAt(@Param("doctorId") Long doctorId,
                         @Param("startsAt") LocalDateTime startsAt,
                         @Param("excludeId") Long excludeId);

    @Query("""
            select count(a) > 0 from Appointment a
            where a.patient.id = :patientId and a.startsAt = :startsAt
              and a.status <> com.clinic.model.AppointmentStatus.CANCELLED
              and a.id <> :excludeId
            """)
    boolean patientBusyAt(@Param("patientId") Long patientId,
                          @Param("startsAt") LocalDateTime startsAt,
                          @Param("excludeId") Long excludeId);

    @Query("""
            select count(a) from Appointment a
            where a.doctor.id = :doctorId
              and a.startsAt >= :dayStart and a.startsAt < :dayEnd
              and a.status <> com.clinic.model.AppointmentStatus.CANCELLED
              and a.id <> :excludeId
            """)
    long countDoctorAppointmentsBetween(@Param("doctorId") Long doctorId,
                                        @Param("dayStart") LocalDateTime dayStart,
                                        @Param("dayEnd") LocalDateTime dayEnd,
                                        @Param("excludeId") Long excludeId);
}
