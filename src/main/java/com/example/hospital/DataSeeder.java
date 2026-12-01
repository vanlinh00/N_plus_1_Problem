package com.example.hospital;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final int TOTAL_DOCTORS = 200;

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

        List<Doctor> doctors = new ArrayList<>(TOTAL_DOCTORS);

        Doctor cardiology = new Doctor("Dr. Elena Vance", "Cardiology");
        cardiology.addAppointment(new Appointment("Alice Morgan", LocalDateTime.of(2026, 12, 1, 9, 0)));
        cardiology.addAppointment(new Appointment("Marcus Chen", LocalDateTime.of(2026, 12, 1, 10, 30)));
        doctors.add(cardiology);

        Doctor neurology = new Doctor("Dr. Samuel Patel", "Neurology");
        neurology.addAppointment(new Appointment("Hannah Brooks", LocalDateTime.of(2026, 12, 1, 11, 15)));
        doctors.add(neurology);

        Doctor pediatrics = new Doctor("Dr. Claire Bennett", "Pediatrics");
        pediatrics.addAppointment(new Appointment("Liam Ortiz", LocalDateTime.of(2026, 12, 2, 8, 45)));
        pediatrics.addAppointment(new Appointment("Sofia Alvarez", LocalDateTime.of(2026, 12, 2, 13, 0)));
        pediatrics.addAppointment(new Appointment("Noah Kim", LocalDateTime.of(2026, 12, 2, 15, 30)));
        doctors.add(pediatrics);

        String[] departments = {"Cardiology", "Neurology", "Pediatrics", "Orthopedics"};
        for (int i = 4; i <= TOTAL_DOCTORS; i++) {
            Doctor doctor = new Doctor("Dr. Doctor #" + i, departments[i % departments.length]);
            doctor.addAppointment(new Appointment("Patient " + i + "A", LocalDateTime.of(2026, 12, 3, 9, 0).plusMinutes(i)));
            doctor.addAppointment(new Appointment("Patient " + i + "B", LocalDateTime.of(2026, 12, 3, 14, 0).plusMinutes(i)));
            doctors.add(doctor);
        }

        doctorRepository.saveAll(doctors);
    }
}
