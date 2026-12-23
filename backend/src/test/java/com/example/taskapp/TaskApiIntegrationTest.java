package com.example.taskapp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

/** Full stack against a real MySQL, including the Flyway migration. Skipped when Docker is unavailable. */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
class TaskApiIntegrationTest {

    @Container
    @ServiceConnection
    static final MySQLContainer mysql = new MySQLContainer("mysql:8.4");

    @Autowired
    MockMvc mvc;

    @Test
    void createReadUpdateDelete() throws Exception {
        String location = mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"First\",\"description\":\"d\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
        assertThat(location).isNotNull();

        mvc.perform(put(location).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Renamed\",\"completed\":true}"))
                .andExpect(status().isOk());

        mvc.perform(get(location))
                .andExpect(jsonPath("$.title").value("Renamed"))
                .andExpect(jsonPath("$.completed").value(true));
        mvc.perform(get("/api/tasks"))
                .andExpect(jsonPath("$.page.totalElements").value(1));

        mvc.perform(delete(location)).andExpect(status().isNoContent());
        mvc.perform(get(location)).andExpect(status().isNotFound());
    }

    @Test
    void unknownSortPropertyReturns400() throws Exception {
        mvc.perform(get("/api/tasks?sort=nope")).andExpect(status().isBadRequest());
    }
}
