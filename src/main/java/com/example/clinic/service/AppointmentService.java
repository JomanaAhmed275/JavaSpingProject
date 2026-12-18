package com.example.clinic.service;

import com.example.clinic.exception.AppointmentNotFoundException;
import com.example.clinic.exception.ConflictException;
import com.example.clinic.exception.DoctorNotFoundException;
import com.example.clinic.exception.PatientNotFoundException;
import com.example.clinic.model.Appointment;
import com.example.clinic.model.Doctor;
import com.example.clinic.model.Patient;
import com.example.clinic.repository.AppointmentRepository;
import com.example.clinic.repository.DoctorRepository;
import com.example.clinic.repository.PatientRepository;
import com.example.clinic.web.dto.AppointmentDto;
import com.example.clinic.web.dto.CreateAppointmentRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AppointmentService {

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
        List<AppointmentDto> result = new ArrayList<>();
        for (Appointment appointment : repository.findAll()) {
            result.add(toDto(appointment));
        }
        return result;
    }

    public AppointmentDto findById(Long id) {
        return toDto(getAppointment(id));
    }

    public AppointmentDto create(CreateAppointmentRequest request) {
        Doctor doctor = getDoctor(request.doctorId());
        Patient patient = getPatient(request.patientId());

        checkAvailability(doctor.getId(), patient.getId(), request.startsAt(), null);

        Appointment appointment = new Appointment(request.startsAt(), request.reason(), "BOOKED", doctor, patient);
        return toDto(repository.save(appointment));
    }

    public AppointmentDto update(Long id, CreateAppointmentRequest request) {
        Appointment appointment = getAppointment(id);
        Doctor doctor = getDoctor(request.doctorId());
        Patient patient = getPatient(request.patientId());

        if (!"CANCELLED".equals(appointment.getStatus())) {
            checkAvailability(doctor.getId(), patient.getId(), request.startsAt(), id);
        }

        appointment.setStartsAt(request.startsAt());
        appointment.setReason(request.reason());
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);
        return toDto(repository.save(appointment));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new AppointmentNotFoundException(id);
        }
        repository.deleteById(id);
    }

    public AppointmentDto cancel(Long id) {
        Appointment appointment = getAppointment(id);
        if (!"BOOKED".equals(appointment.getStatus())) {
            throw new ConflictException("Only BOOKED appointments can be cancelled");
        }
        appointment.setStatus("CANCELLED");
        return toDto(repository.save(appointment));
    }

    public AppointmentDto done(Long id) {
        Appointment appointment = getAppointment(id);
        if (!"BOOKED".equals(appointment.getStatus())) {
            throw new ConflictException("Only BOOKED appointments can be marked as done");
        }
        appointment.setStatus("DONE");
        return toDto(repository.save(appointment));
    }

    public List<AppointmentDto> findByDoctor(Long doctorId) {
        getDoctor(doctorId);
        List<AppointmentDto> result = new ArrayList<>();
        for (Appointment appointment : repository.findByDoctorId(doctorId)) {
            result.add(toDto(appointment));
        }
        return result;
    }

    public List<AppointmentDto> findByPatient(Long patientId) {
        getPatient(patientId);
        List<AppointmentDto> result = new ArrayList<>();
        for (Appointment appointment : repository.findByPatientId(patientId)) {
            result.add(toDto(appointment));
        }
        return result;
    }

    private void checkAvailability(Long doctorId, Long patientId, LocalDateTime startsAt, Long excludedId) {
        boolean doctorConflict;
        boolean patientConflict;

        if (excludedId == null) {
            doctorConflict = repository.existsByDoctorIdAndStartsAtAndStatusNot(
                    doctorId, startsAt, "CANCELLED");
            patientConflict = repository.existsByPatientIdAndStartsAtAndStatusNot(
                    patientId, startsAt, "CANCELLED");
        } else {
            doctorConflict = repository.existsByDoctorIdAndStartsAtAndStatusNotAndIdNot(
                    doctorId, startsAt, "CANCELLED", excludedId);
            patientConflict = repository.existsByPatientIdAndStartsAtAndStatusNotAndIdNot(
                    patientId, startsAt, "CANCELLED", excludedId);
        }

        if (doctorConflict) {
            throw new ConflictException("Doctor already has an appointment at this time");
        }
        if (patientConflict) {
            throw new ConflictException("Patient already has an appointment at this time");
        }

        LocalDateTime startOfDay = startsAt.toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1).minusNanos(1);

        long dailyAppointments;

        if (excludedId == null) {
            dailyAppointments = repository.countByDoctorIdAndStartsAtBetweenAndStatusNot(
                    doctorId, startOfDay, endOfDay, "CANCELLED");
        } else {
            dailyAppointments = repository.countByDoctorIdAndStartsAtBetweenAndStatusNotAndIdNot(
                    doctorId, startOfDay, endOfDay, "CANCELLED", excludedId);
        }

        if (dailyAppointments >= 8) {
            throw new ConflictException("Doctor cannot have more than 8 appointments per day");
        }
    }

    private Appointment getAppointment(Long id) {
        Optional<Appointment> appointment = repository.findById(id);
        if (appointment.isEmpty()) {
            throw new AppointmentNotFoundException(id);
        }
        return appointment.get();
    }

    private Doctor getDoctor(Long id) {
        Optional<Doctor> doctor = doctorRepository.findById(id);
        if (doctor.isEmpty()) {
            throw new DoctorNotFoundException(id);
        }
        return doctor.get();
    }

    private Patient getPatient(Long id) {
        Optional<Patient> patient = patientRepository.findById(id);
        if (patient.isEmpty()) {
            throw new PatientNotFoundException(id);
        }
        return patient.get();
    }

    private AppointmentDto toDto(Appointment appointment) {
        return new AppointmentDto(
                appointment.getId(),
                appointment.getStartsAt(),
                appointment.getReason(),
                appointment.getStatus(),
                appointment.getDoctor().getId(),
                appointment.getDoctor().getName(),
                appointment.getPatient().getId(),
                appointment.getPatient().getName());
    }
}
