package com.example.clinic.service;

import com.example.clinic.exception.ConflictException;
import com.example.clinic.exception.PatientNotFoundException;
import com.example.clinic.model.Patient;
import com.example.clinic.repository.AppointmentRepository;
import com.example.clinic.repository.PatientRepository;
import com.example.clinic.web.dto.CreatePatientRequest;
import com.example.clinic.web.dto.PatientDto;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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

    public PatientDto create(CreatePatientRequest request) {
        if (repository.existsByPhone(request.phone())) {
            throw new ConflictException("Phone number already exists");
        }
        Patient patient = new Patient(request.name(), request.phone(), request.birthDate());
        return toDto(repository.save(patient));
    }

    public PatientDto update(Long id, CreatePatientRequest request) {
        Patient patient = getPatient(id);
        if (repository.existsByPhoneAndIdNot(request.phone(), id)) {
            throw new ConflictException("Phone number already exists");
        }
        patient.setName(request.name());
        patient.setPhone(request.phone());
        patient.setBirthDate(request.birthDate());
        return toDto(repository.save(patient));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new PatientNotFoundException(id);
        }
        if (appointmentRepository.existsByPatientId(id)) {
            throw new ConflictException("Cannot delete patient because appointments exist");
        }
        repository.deleteById(id);
    }

    private Patient getPatient(Long id) {
        Optional<Patient> patient = repository.findById(id);
        if (patient.isEmpty()) {
            throw new PatientNotFoundException(id);
        }
        return patient.get();
    }

    private PatientDto toDto(Patient patient) {
        int age = 0;
        if (patient.getBirthDate() != null) {
            age = Period.between(patient.getBirthDate(), LocalDate.now()).getYears();
        }
        return new PatientDto(patient.getId(), patient.getName(), patient.getPhone(), patient.getBirthDate(), age);
    }
}
