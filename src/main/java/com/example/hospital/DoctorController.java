package com.example.hospital;

import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

    public record DoctorSummaryResponse(
            Long id,
            String fullName,
            String department,
            int appointmentCount
    ) {}
}
