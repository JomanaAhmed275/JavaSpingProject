package com.example.clinic.service;

import com.example.clinic.exception.ConflictException;
import com.example.clinic.exception.DoctorNotFoundException;
import com.example.clinic.model.Doctor;
import com.example.clinic.repository.AppointmentRepository;
import com.example.clinic.repository.DoctorRepository;
import com.example.clinic.web.dto.CreateDoctorRequest;
import com.example.clinic.web.dto.DoctorDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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

    public DoctorDto create(CreateDoctorRequest request) {
        Doctor doctor = new Doctor(request.name(), request.specialty(), request.room());
        return toDto(repository.save(doctor));
    }

    public DoctorDto update(Long id, CreateDoctorRequest request) {
        Doctor doctor = getDoctor(id);
        doctor.setName(request.name());
        doctor.setSpecialty(request.specialty());
        doctor.setRoom(request.room());
        return toDto(repository.save(doctor));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new DoctorNotFoundException(id);
        }
        if (appointmentRepository.existsByDoctorId(id)) {
            throw new ConflictException("Cannot delete doctor because appointments exist");
        }
        repository.deleteById(id);
    }

    private Doctor getDoctor(Long id) {
        Optional<Doctor> doctor = repository.findById(id);
        if (doctor.isEmpty()) {
            throw new DoctorNotFoundException(id);
        }
        return doctor.get();
    }

    private DoctorDto toDto(Doctor doctor) {
        return new DoctorDto(doctor.getId(), doctor.getName(), doctor.getSpecialty(), doctor.getRoom());
    }
}
