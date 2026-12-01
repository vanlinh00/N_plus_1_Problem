package com.example.hospital;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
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
                .andExpect(header().string("X-SQL-Query-Count", "201"))
                .andExpect(jsonPath("$.length()").value(200))
                .andExpect(jsonPath("$[0].fullName").value("Dr. Elena Vance"))
                .andExpect(jsonPath("$[0].appointmentCount").value(2))
                .andExpect(jsonPath("$[1].appointmentCount").value(1))
                .andExpect(jsonPath("$[2].appointmentCount").value(3));

        // 1 query for all doctors + 200 queries for each doctor's lazy appointments
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(201L);
    }

    @Test
    void joinFetchEndpointExecutesSingleQuery() throws Exception {
        mockMvc.perform(get("/api/doctors/with-join-fetch"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-SQL-Query-Count", "1"))
                .andExpect(jsonPath("$.length()").value(200))
                .andExpect(jsonPath("$[0].fullName").value("Dr. Elena Vance"))
                .andExpect(jsonPath("$[0].appointmentCount").value(2))
                .andExpect(jsonPath("$[1].appointmentCount").value(1))
                .andExpect(jsonPath("$[2].appointmentCount").value(3));

        // Single query using LEFT JOIN FETCH
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(1L);
    }
}
