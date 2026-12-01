package com.example.hospital;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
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

    @GetMapping("/n-plus-one")
    @Transactional(readOnly = true)
    public List<DoctorWithAppointmentsResponse> getDoctorsWithNPlusOne() {
        System.out.println("=== [N+1] Step 1: Query all doctors ===");
        List<Doctor> doctors = doctorRepository.findAll();

        System.out.println("=== [N+1] Step 2: Access appointments per doctor ===");
        AtomicInteger counter = new AtomicInteger(0);

        return doctors.stream()
                .map(doctor -> {
                    System.out.println("Fetching appointments for doctor #" + counter.incrementAndGet()
                            + ": " + doctor.getFullName());
                    List<String> patients = doctor.getAppointments().stream()
                            .map(Appointment::getPatientName)
                            .toList();

                    return new DoctorWithAppointmentsResponse(
                            doctor.getId(),
                            doctor.getFullName(),
                            doctor.getDepartment(),
                            patients
                    );
                })
                .toList();
    }

    @GetMapping("/fixed-join-fetch")
    @Transactional(readOnly = true)
    public List<DoctorWithAppointmentsResponse> getDoctorsFixedWithJoinFetch() {
        System.out.println("=== [JOIN FETCH] Single query for doctors and appointments ===");
        List<Doctor> doctors = doctorRepository.findAllWithAppointments();

        return doctors.stream()
                .map(doctor -> {
                    List<String> patients = doctor.getAppointments().stream()
                            .map(Appointment::getPatientName)
                            .toList();

                    return new DoctorWithAppointmentsResponse(
                            doctor.getId(),
                            doctor.getFullName(),
                            doctor.getDepartment(),
                            patients
                    );
                })
                .toList();
    }

    public record DoctorWithAppointmentsResponse(
            Long id,
            String fullName,
            String department,
            List<String> patients
    ) {}
}
