package com.example.clinic.service;

import com.example.clinic.dto.request.AppointmentRequestDTO;
import com.example.clinic.dto.response.AppointmentResponseDTO;
import com.example.clinic.entity.Appointment;
import com.example.clinic.entity.Doctor;
import com.example.clinic.entity.Patient;
import com.example.clinic.exception.ConflictException;
import com.example.clinic.exception.ResourceNotFoundException;
import com.example.clinic.repository.AppointmentRepository;
import com.example.clinic.repository.DoctorRepository;
import com.example.clinic.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    public AppointmentResponseDTO createAppointment(
            AppointmentRequestDTO request
    ) {

        Doctor doctor = findDoctor(request.doctorId());
        Patient patient = findPatient(request.patientId());

        checkAvailability(
                doctor.getId(),
                patient.getId(),
                request.startsAt(),
                null
        );

        Appointment appointment = new Appointment();

        appointment.setStartsAt(request.startsAt());
        appointment.setReason(request.reason());
        appointment.setStatus("BOOKED");
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);

        return mapToResponse(appointmentRepository.save(appointment));
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponseDTO> getAllAppointments() {

        return appointmentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AppointmentResponseDTO getAppointmentById(Long id) {

        return mapToResponse(findAppointment(id));
    }

    public AppointmentResponseDTO updateAppointment(
            Long id,
            AppointmentRequestDTO request
    ) {

        Appointment appointment = findAppointment(id);

        Doctor doctor = findDoctor(request.doctorId());
        Patient patient = findPatient(request.patientId());

        if (!"CANCELLED".equals(appointment.getStatus())) {

            checkAvailability(
                    doctor.getId(),
                    patient.getId(),
                    request.startsAt(),
                    id
            );
        }

        appointment.setStartsAt(request.startsAt());
        appointment.setReason(request.reason());
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);

        return mapToResponse(appointmentRepository.save(appointment));
    }

    public void deleteAppointment(Long id) {

        Appointment appointment = findAppointment(id);

        appointmentRepository.delete(appointment);
    }

    public AppointmentResponseDTO cancelAppointment(Long id) {

        Appointment appointment = findAppointment(id);

        if (!"BOOKED".equals(appointment.getStatus())) {
            throw new ConflictException(
                    "Only BOOKED appointments can be cancelled"
            );
        }

        appointment.setStatus("CANCELLED");

        return mapToResponse(appointmentRepository.save(appointment));
    }

    public AppointmentResponseDTO doneAppointment(Long id) {

        Appointment appointment = findAppointment(id);

        if (!"BOOKED".equals(appointment.getStatus())) {
            throw new ConflictException(
                    "Only BOOKED appointments can be marked as done"
            );
        }

        appointment.setStatus("DONE");

        return mapToResponse(appointmentRepository.save(appointment));
    }
    @Transactional(readOnly = true)
    public List<AppointmentResponseDTO> getDoctorAppointments(Long doctorId) {

        findDoctor(doctorId);

        return appointmentRepository.findByDoctorId(doctorId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponseDTO> getPatientAppointments(Long patientId) {

        findPatient(patientId);

        return appointmentRepository.findByPatientId(patientId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private void checkAvailability(
            Long doctorId,
            Long patientId,
            LocalDateTime startsAt,
            Long excludedId
    ) {

        boolean doctorConflict;
        boolean patientConflict;

        if (excludedId == null) {

            doctorConflict =
                    appointmentRepository.existsByDoctorIdAndStartsAtAndStatusNot(
                            doctorId, startsAt, "CANCELLED"
                    );

            patientConflict =
                    appointmentRepository.existsByPatientIdAndStartsAtAndStatusNot(
                            patientId, startsAt, "CANCELLED"
                    );

        } else {

            doctorConflict =
                    appointmentRepository.existsByDoctorIdAndStartsAtAndStatusNotAndIdNot(
                            doctorId, startsAt, "CANCELLED", excludedId
                    );

            patientConflict =
                    appointmentRepository.existsByPatientIdAndStartsAtAndStatusNotAndIdNot(
                            patientId, startsAt, "CANCELLED", excludedId
                    );
        }

        if (doctorConflict) {
            throw new ConflictException(
                    "Doctor already has an appointment at this time"
            );
        }

        if (patientConflict) {
            throw new ConflictException(
                    "Patient already has an appointment at this time"
            );
        }

        LocalDateTime startOfDay = startsAt.toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1).minusNanos(1);

        long dailyAppointments;

        if (excludedId == null) {

            dailyAppointments =
                    appointmentRepository.countByDoctorIdAndStartsAtBetweenAndStatusNot(
                            doctorId,
                            startOfDay,
                            endOfDay,
                            "CANCELLED"
                    );

        } else {

            dailyAppointments =
                    appointmentRepository.countByDoctorIdAndStartsAtBetweenAndStatusNotAndIdNot(
                            doctorId,
                            startOfDay,
                            endOfDay,
                            "CANCELLED",
                            excludedId
                    );
        }

        if (dailyAppointments >= 8) {
            throw new ConflictException(
                    "Doctor cannot have more than 8 appointments per day"
            );
        }
    }

    private Appointment findAppointment(Long id) {

        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Appointment not found with id: " + id
                ));
    }

    private Doctor findDoctor(Long id) {

        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Doctor not found with id: " + id
                ));
    }

    private Patient findPatient(Long id) {

        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Patient not found with id: " + id
                ));
    }

    private AppointmentResponseDTO mapToResponse(Appointment appointment) {return new AppointmentResponseDTO(
            appointment.getId(),
            appointment.getStartsAt(),
            appointment.getReason(),
            appointment.getStatus(),
            appointment.getDoctor().getId(),
            appointment.getDoctor().getName(),
            appointment.getPatient().getId(),
            appointment.getPatient().getName()
    );
    }
}