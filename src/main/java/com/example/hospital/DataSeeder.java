package com.example.hospital;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataSeeder implements CommandLineRunner {

    private final DoctorRepository doctorRepository;

    public DataSeeder(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (doctorRepository.count() > 0) {
            return;
        }

        String[] departments = {"Cardiology", "Neurology", "Pediatrics", "Orthopedics", "Dermatology"};
        List<Doctor> doctors = new ArrayList<>(200);

        for (int i = 1; i <= 200; i++) {
            String department = departments[(i - 1) % departments.length];
            Doctor doctor = new Doctor("Dr. Doctor " + i, department);

            int appointmentCount = (i % 4) + 2; // 2 to 5 appointments per doctor
            for (int j = 1; j <= appointmentCount; j++) {
                doctor.addAppointment(new Appointment(
                        "Patient " + i + "-" + j,
                        LocalDateTime.of(2026, 12, (j % 28) + 1, 8 + j, 0)
                ));
            }
            doctors.add(doctor);
        }

        doctorRepository.saveAll(doctors);
    }
}
