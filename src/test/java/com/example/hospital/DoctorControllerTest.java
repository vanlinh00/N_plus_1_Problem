package com.example.hospital;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class DoctorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    private Statistics statistics;

    @BeforeEach
    void setUp() {
        statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();
    }

    @Test
    void nPlusOneEndpointTriggersExtraQueries() throws Exception {
        mockMvc.perform(get("/api/doctors/n-plus-one"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].fullName").value("Dr. Elena Vance"))
                .andExpect(jsonPath("$[0].appointmentCount").value(2))
                .andExpect(jsonPath("$[1].appointmentCount").value(1))
                .andExpect(jsonPath("$[2].appointmentCount").value(3));

        // 1 query for all doctors + 3 queries for each doctor's lazy appointments
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(4L);
    }

    @Test
    void joinFetchEndpointExecutesSingleQuery() throws Exception {
        mockMvc.perform(get("/api/doctors/with-join-fetch"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].fullName").value("Dr. Elena Vance"))
                .andExpect(jsonPath("$[0].appointmentCount").value(2))
                .andExpect(jsonPath("$[1].appointmentCount").value(1))
                .andExpect(jsonPath("$[2].appointmentCount").value(3));

        // Single query using LEFT JOIN FETCH
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(1L);
    }

    @Test
    void createDoctorAndAddAppointment() throws Exception {
        mockMvc.perform(post("/api/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "Dr. Lucas Wright",
                                  "department": "Orthopedics"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.fullName").value("Dr. Lucas Wright"))
                .andExpect(jsonPath("$.appointmentCount").value(0));

        mockMvc.perform(post("/api/doctors/4/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "patientName": "Oliver Grant",
                                  "scheduledAt": "2026-12-03T10:00:00"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.patientName").value("Oliver Grant"));

        mockMvc.perform(get("/api/doctors/4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Dr. Lucas Wright"))
                .andExpect(jsonPath("$.appointments.length()").value(1));
    }
}
