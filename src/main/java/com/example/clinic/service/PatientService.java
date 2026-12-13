package com.example.clinic.service;

import com.example.clinic.dto.request.PatientRequestDTO;
import com.example.clinic.dto.response.PatientResponseDTO;
import com.example.clinic.entity.Patient;
import com.example.clinic.exception.ConflictException;
import com.example.clinic.exception.ResourceNotFoundException;
import com.example.clinic.repository.AppointmentRepository;
import com.example.clinic.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Period;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PatientService {

    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;

    public PatientResponseDTO createPatient(PatientRequestDTO request) {

        if (patientRepository.existsByPhone(request.phone())) {
            throw new ConflictException("Phone number already exists");
        }

        Patient patient = new Patient();
        patient.setName(request.name());
        patient.setPhone(request.phone());
        patient.setBirthDate(request.birthDate());

        return mapToResponse(patientRepository.save(patient));
    }

    @Transactional(readOnly = true)
    public List<PatientResponseDTO> getAllPatients() {

        return patientRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PatientResponseDTO getPatientById(Long id) {

        Patient patient = findPatient(id);
        return mapToResponse(patient);
    }

    public PatientResponseDTO updatePatient(
            Long id,
            PatientRequestDTO request
    ) {

        Patient patient = findPatient(id);

        if (patientRepository.existsByPhoneAndIdNot(
                request.phone(), id
        )) {
            throw new ConflictException("Phone number already exists");
        }

        patient.setName(request.name());
        patient.setPhone(request.phone());
        patient.setBirthDate(request.birthDate());

        return mapToResponse(patientRepository.save(patient));
    }

    public void deletePatient(Long id) {

        Patient patient = findPatient(id);

        if (appointmentRepository.existsByPatientId(id)) {
            throw new ConflictException(
                    "Cannot delete patient because appointments exist"
            );
        }

        patientRepository.delete(patient);
    }

    private Patient findPatient(Long id) {

        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Patient not found with id: " + id
                ));
    }

    private PatientResponseDTO mapToResponse(Patient patient) {

        int age = 0;

        if (patient.getBirthDate() != null) {
            age = Period.between(
                    patient.getBirthDate(),
                    LocalDate.now()
            ).getYears();
        }

        return new PatientResponseDTO(
                patient.getId(),
                patient.getName(),
                patient.getPhone(),
                patient.getBirthDate(),
                age
        );
    }
}