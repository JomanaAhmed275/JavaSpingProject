package com.example.clinic.controller;

import com.example.clinic.dto.request.AppointmentRequestDTO;
import com.example.clinic.dto.response.AppointmentResponseDTO;
import com.example.clinic.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponseDTO createAppointment(
            @Valid @RequestBody AppointmentRequestDTO request) {
        return appointmentService.createAppointment(request);
    }

    @GetMapping
    public List<AppointmentResponseDTO> getAllAppointments() {
        return appointmentService.getAllAppointments();
    }

    @GetMapping("/{id}")
    public AppointmentResponseDTO getAppointmentById(@PathVariable Long id) {
        return appointmentService.getAppointmentById(id);
    }

    @PutMapping("/{id}")
    public AppointmentResponseDTO updateAppointment(
            @PathVariable Long id,
            @Valid @RequestBody AppointmentRequestDTO request) {
        return appointmentService.updateAppointment(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAppointment(@PathVariable Long id) {
        appointmentService.deleteAppointment(id);
    }

    @PutMapping("/{id}/cancel")
    public AppointmentResponseDTO cancelAppointment(@PathVariable Long id) {
        return appointmentService.cancelAppointment(id);
    }

    @PutMapping("/{id}/done")
    public AppointmentResponseDTO doneAppointment(@PathVariable Long id) {
        return appointmentService.doneAppointment(id);
    }

    @GetMapping("/doctor/{id}")
    public List<AppointmentResponseDTO> getDoctorAppointments(@PathVariable Long id) {
        return appointmentService.getDoctorAppointments(id);
    }

    @GetMapping("/patient/{id}")
    public List<AppointmentResponseDTO> getPatientAppointments(@PathVariable Long id) {
        return appointmentService.getPatientAppointments(id);
    }
}