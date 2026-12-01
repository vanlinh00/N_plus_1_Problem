package com.example.hospital;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorRepository doctorRepository;

    public DoctorController(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    // Triggers N+1 if each doctor's appointments are accessed
    @GetMapping("/n-plus-one")
    @Transactional(readOnly = true)
    public List<DoctorSummaryResponse> getDoctorsWithNPlusOne() {
        return doctorRepository.findAll().stream()
                .map(doctor -> new DoctorSummaryResponse(
                        doctor.getId(),
                        doctor.getFullName(),
                        doctor.getDepartment(),
                        doctor.getAppointments().size()
                ))
                .toList();
    }

    // Fixed version using LEFT JOIN FETCH (requires findAllWithAppointments() in DoctorRepository)
    @GetMapping("/with-join-fetch")
    @Transactional(readOnly = true)
    public List<DoctorSummaryResponse> getDoctorsWithJoinFetch() {
        return doctorRepository.findAllWithAppointments().stream()
                .map(doctor -> new DoctorSummaryResponse(
                        doctor.getId(),
                        doctor.getFullName(),
                        doctor.getDepartment(),
                        doctor.getAppointments().size()
                ))
                .toList();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ResponseEntity<DoctorDetailResponse> getDoctorById(@PathVariable Long id) {
        return doctorRepository.findByIdWithAppointments(id)
                .map(doctor -> ResponseEntity.ok(new DoctorDetailResponse(
                        doctor.getId(),
                        doctor.getFullName(),
                        doctor.getDepartment(),
                        doctor.getAppointments().stream()
                                .map(appointment -> new AppointmentResponse(
                                        appointment.getId(),
                                        appointment.getPatientName(),
                                        appointment.getScheduledAt()
                                ))
                                .toList()
                )))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @Transactional
    public ResponseEntity<DoctorSummaryResponse> createDoctor(@RequestBody CreateDoctorRequest request) {
        if (request == null || request.fullName() == null || request.fullName().isBlank()
                || request.department() == null || request.department().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "fullName and department are required");
        }

        Doctor saved = doctorRepository.save(new Doctor(request.fullName().trim(), request.department().trim()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new DoctorSummaryResponse(
                        saved.getId(),
                        saved.getFullName(),
                        saved.getDepartment(),
                        0
                ));
    }

    @PostMapping("/{id}/appointments")
    @Transactional
    public ResponseEntity<AppointmentResponse> addAppointment(
            @PathVariable Long id,
            @RequestBody CreateAppointmentRequest request
    ) {
        if (request == null || request.patientName() == null || request.patientName().isBlank()
                || request.scheduledAt() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "patientName and scheduledAt are required");
        }

        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));

        Appointment appointment = new Appointment(request.patientName().trim(), request.scheduledAt());
        doctor.addAppointment(appointment);
        doctorRepository.saveAndFlush(doctor);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AppointmentResponse(
                        appointment.getId(),
                        appointment.getPatientName(),
                        appointment.getScheduledAt()
                ));
    }

    public record DoctorSummaryResponse(
            Long id,
            String fullName,
            String department,
            int appointmentCount
    ) {}

    public record AppointmentResponse(
            Long id,
            String patientName,
            LocalDateTime scheduledAt
    ) {}

    public record DoctorDetailResponse(
            Long id,
            String fullName,
            String department,
            List<AppointmentResponse> appointments
    ) {}

    public record CreateDoctorRequest(
            String fullName,
            String department
    ) {}

    public record CreateAppointmentRequest(
            String patientName,
            LocalDateTime scheduledAt
    ) {}
}
