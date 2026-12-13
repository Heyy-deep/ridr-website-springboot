package com.ridr.website;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class RidrApiIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void servesStaticLandingPageAndHealth() throws Exception {
        mockMvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("RIDR")));

        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void telemetryLifecycleStartTickAndRefuel() throws Exception {
        mockMvc.perform(get("/api/telemetry"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bikeName").value("FURY"))
                .andExpect(jsonPath("$.bikeModel").value("Himalayan 450"));

        mockMvc.perform(post("/api/telemetry/ride/toggle").param("riding", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.riding").value(true));

        mockMvc.perform(post("/api/telemetry/tick"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.odometerKm").value(greaterThan(2670.0)));

        mockMvc.perform(post("/api/telemetry/refuel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fuelLevel").value(100))
                .andExpect(jsonPath("$.estRangeKm").value(288));
    }

    @Test
    void garageListsComponentsAndMarksServiced() throws Exception {
        mockMvc.perform(get("/api/garage"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)));

        mockMvc.perform(post("/api/garage/chain-sprocket/service"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lifePercent").value(100))
                .andExpect(jsonPath("$.kmSinceService").value(0));

        mockMvc.perform(post("/api/garage/unknown-part/service"))
                .andExpect(status().isNotFound());
    }

    @Test
    void betaWaitlistPersistsAndValidatesEmails() throws Exception {
        mockMvc.perform(post("/api/beta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"rider@example.com\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("rider@example.com"))
                .andExpect(jsonPath("$.alreadyRegistered").value(false));

        mockMvc.perform(post("/api/beta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"RIDER@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alreadyRegistered").value(true));

        mockMvc.perform(post("/api/beta")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void coachRespondsWithTelemetryContext() throws Exception {
        mockMvc.perform(post("/api/coach/ask")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"What is my fuel range?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bikeName").value("FURY"))
                .andExpect(jsonPath("$.reply").value(containsString("range")));
    }
}
