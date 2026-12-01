package com.example.hospital;

import java.time.LocalDateTime;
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

        Doctor cardiology = new Doctor("Dr. Elena Vance", "Cardiology");
        cardiology.addAppointment(new Appointment("Alice Morgan", LocalDateTime.of(2026, 12, 1, 9, 0)));
        cardiology.addAppointment(new Appointment("Marcus Chen", LocalDateTime.of(2026, 12, 1, 10, 30)));

        Doctor neurology = new Doctor("Dr. Samuel Patel", "Neurology");
        neurology.addAppointment(new Appointment("Hannah Brooks", LocalDateTime.of(2026, 12, 1, 11, 15)));

        Doctor pediatrics = new Doctor("Dr. Claire Bennett", "Pediatrics");
        pediatrics.addAppointment(new Appointment("Liam Ortiz", LocalDateTime.of(2026, 12, 2, 8, 45)));
        pediatrics.addAppointment(new Appointment("Sofia Alvarez", LocalDateTime.of(2026, 12, 2, 13, 0)));
        pediatrics.addAppointment(new Appointment("Noah Kim", LocalDateTime.of(2026, 12, 2, 15, 30)));

        doctorRepository.saveAll(List.of(cardiology, neurology, pediatrics));
    }
}
