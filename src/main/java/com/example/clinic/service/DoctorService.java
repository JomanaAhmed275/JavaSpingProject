package com.example.clinic.service;

import com.example.clinic.dto.request.DoctorRequestDTO;
import com.example.clinic.dto.response.DoctorResponseDTO;
import com.example.clinic.entity.Doctor;
import com.example.clinic.exception.ConflictException;
import com.example.clinic.exception.ResourceNotFoundException;
import com.example.clinic.repository.AppointmentRepository;
import com.example.clinic.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;

    public DoctorResponseDTO createDoctor(DoctorRequestDTO request) {

        Doctor doctor = new Doctor();
        doctor.setName(request.name());
        doctor.setSpecialty(request.specialty());
        doctor.setRoom(request.room());

        return mapToResponse(doctorRepository.save(doctor));
    }

    @Transactional(readOnly = true)
    public List<DoctorResponseDTO> getAllDoctors() {

        return doctorRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DoctorResponseDTO getDoctorById(Long id) {

        Doctor doctor = findDoctor(id);
        return mapToResponse(doctor);
    }

    public DoctorResponseDTO updateDoctor(Long id, DoctorRequestDTO request) {

        Doctor doctor = findDoctor(id);

        doctor.setName(request.name());
        doctor.setSpecialty(request.specialty());
        doctor.setRoom(request.room());

        return mapToResponse(doctorRepository.save(doctor));
    }

    public void deleteDoctor(Long id) {

        Doctor doctor = findDoctor(id);

        if (appointmentRepository.existsByDoctorId(id)) {
            throw new ConflictException(
                    "Cannot delete doctor because appointments exist"
            );
        }

        doctorRepository.delete(doctor);
    }

    private Doctor findDoctor(Long id) {

        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Doctor not found with id: " + id
                ));
    }

    private DoctorResponseDTO mapToResponse(Doctor doctor) {

        return new DoctorResponseDTO(
                doctor.getId(),
                doctor.getName(),
                doctor.getSpecialty(),
                doctor.getRoom()
        );
    }
}