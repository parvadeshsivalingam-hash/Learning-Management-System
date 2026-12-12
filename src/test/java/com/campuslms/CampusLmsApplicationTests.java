package com.campuslms;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class CampusLmsApplicationTests {

    @Test
    void contextLoads() {
        // Verifies that the full Spring application context starts with the test profile.
    }
}
