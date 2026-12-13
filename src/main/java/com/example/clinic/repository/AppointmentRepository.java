package com.example.clinic.repository;

import com.example.clinic.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    boolean existsByDoctorIdAndStartsAtAndStatusNot(
            Long doctorId, LocalDateTime startsAt, String status);

    boolean existsByPatientIdAndStartsAtAndStatusNot(
            Long patientId, LocalDateTime startsAt, String status);

    boolean existsByDoctorIdAndStartsAtAndStatusNotAndIdNot(
            Long doctorId, LocalDateTime startsAt, String status, Long id);

    boolean existsByPatientIdAndStartsAtAndStatusNotAndIdNot(
            Long patientId, LocalDateTime startsAt, String status, Long id);

    long countByDoctorIdAndStartsAtBetweenAndStatusNot(
            Long doctorId, LocalDateTime start, LocalDateTime end, String status);

    long countByDoctorIdAndStartsAtBetweenAndStatusNotAndIdNot(
            Long doctorId, LocalDateTime start, LocalDateTime end, String status, Long id);

    List<Appointment> findByDoctorId(Long doctorId);

    List<Appointment> findByPatientId(Long patientId);

    boolean existsByDoctorId(Long doctorId);

    boolean existsByPatientId(Long patientId);
}