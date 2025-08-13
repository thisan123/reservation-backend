package com.reservation;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.r2dbc.url=r2dbc:h2:mem:///testdb",
    "spring.flyway.url=jdbc:h2:mem:testdb"
})
class ReservationBackendApplicationTests {

    @Test
    void contextLoads() {
        // Test that the Spring context loads successfully
    }
}
