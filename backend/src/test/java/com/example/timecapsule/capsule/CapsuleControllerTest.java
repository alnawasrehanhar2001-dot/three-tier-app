package com.example.timecapsule.capsule;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** Web layer only; needs neither Docker nor a database. */
@WebMvcTest(CapsuleController.class)
class CapsuleControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    CapsuleService service;

    @Test
    void sealingReturns201WithLocation() throws Exception {
        Instant opensAt = Instant.parse("2099-01-01T00:00:00Z");
        when(service.seal(any())).thenReturn(
                new CapsuleResponse(7L, "To me", null, true, opensAt, Instant.now(), 0));

        mvc.perform(post("/api/capsules").contentType(MediaType.APPLICATION_JSON)
                        .content(json("To me", "Hi", "2099-01-01T00:00:00Z")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/capsules/7"))
                .andExpect(header().exists("X-Served-By"));
    }

    @ParameterizedTest
    @CsvSource({
            "' ',   Hi,  2099-01-01T00:00:00Z, title",
            "To me, ' ', 2099-01-01T00:00:00Z, message",
            "To me, Hi,  2001-01-01T00:00:00Z, opensAt",
            "To me, Hi,  9999-01-01T00:00:00Z, openingWithinRange"})
    void invalidCapsuleIsRejected(String title, String message, String opensAt, String field) throws Exception {
        mvc.perform(post("/api/capsules").contentType(MediaType.APPLICATION_JSON)
                        .content(json(title, message, opensAt)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors." + field).exists());
        verifyNoInteractions(service);
    }

    @Test
    void unknownCapsuleReturns404() throws Exception {
        when(service.get(99L)).thenThrow(new CapsuleNotFoundException(99L));

        mvc.perform(get("/api/capsules/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Capsule 99 not found"));
    }

    private static String json(String title, String message, String opensAt) {
        return "{\"title\":\"%s\",\"message\":\"%s\",\"opensAt\":\"%s\"}".formatted(title, message, opensAt);
    }
}
