package com.example.timecapsule;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

/** Full stack against a real MySQL, including the Flyway migration. Skipped when Docker is unavailable. */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
class CapsuleApiIntegrationTest {

    @Container
    @ServiceConnection
    static final MySQLContainer mysql = new MySQLContainer("mysql:8.4");

    @Autowired
    MockMvc mvc;

    @MockitoBean
    Clock clock;

    @Test
    void messageStaysHiddenUntilTheOpeningTime() throws Exception {
        Instant opensAt = Instant.now().plus(1, ChronoUnit.HOURS).truncatedTo(ChronoUnit.SECONDS);

        when(clock.instant()).thenReturn(opensAt.minusSeconds(1));
        String location = mvc.perform(post("/api/capsules").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"To me\",\"message\":\"top-secret\",\"opensAt\":\"" + opensAt + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(content().string(not(containsString("top-secret"))))
                .andReturn().getResponse().getHeader("Location");
        for (String url : new String[] {location, "/api/capsules", "/api/capsules?sort=message"}) {
            mvc.perform(get(url))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("To me")))
                    .andExpect(content().string(not(containsString("top-secret"))));
        }
        mvc.perform(post(location + "/hearts")).andExpect(status().isConflict());

        when(clock.instant()).thenReturn(opensAt);
        mvc.perform(get(location))
                .andExpect(jsonPath("$.sealed").value(false))
                .andExpect(jsonPath("$.message").value("top-secret"));
        mvc.perform(post(location + "/hearts")).andExpect(jsonPath("$.hearts").value(1));
        mvc.perform(post(location + "/hearts")).andExpect(jsonPath("$.hearts").value(2));
    }

    @Test
    void heartOnUnknownCapsuleReturns404() throws Exception {
        when(clock.instant()).thenReturn(Instant.now());
        mvc.perform(post("/api/capsules/999999/hearts")).andExpect(status().isNotFound());
    }
}
