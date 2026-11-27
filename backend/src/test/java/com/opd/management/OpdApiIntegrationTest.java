package com.opd.management;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OpdApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void completesAppointmentAndListsConsultationForPatient() throws Exception {
        MvcResult patientResult = mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Aarav Patel","gender":"MALE","age":28,"phoneNumber":"9876543210"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        long patientId = readId(patientResult);

        mockMvc.perform(get("/api/patients").param("search", "9876543210"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Aarav Patel"));

        String appointmentJson = objectMapper.createObjectNode()
                .put("patientId", patientId)
                .put("doctorName", "Dr. Mehta")
                .put("appointmentDateTime", LocalDateTime.now().plusDays(1).withNano(0).toString())
                .toString();
        MvcResult appointmentResult = mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(appointmentJson))
                .andExpect(status().isCreated())
                .andReturn();
        long appointmentId = readId(appointmentResult);

        mockMvc.perform(get("/api/appointments/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(appointmentId));

        String consultationJson = objectMapper.createObjectNode()
                .put("appointmentId", appointmentId)
                .put("bloodPressure", "120/80")
                .put("temperature", 36.7)
                .put("notes", "Routine follow-up; stable.")
                .toString();
        mockMvc.perform(post("/api/consultations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(consultationJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.patientId").value(patientId))
                .andExpect(jsonPath("$.bloodPressure").value("120/80"));

        mockMvc.perform(get("/api/consultations/patient/{patientId}", patientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].notes").value("Routine follow-up; stable."));

        mockMvc.perform(get("/api/appointments/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mockMvc.perform(post("/api/consultations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(consultationJson))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsInvalidPatientAndUnknownPatientAppointment() throws Exception {
        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","gender":"MALE","age":28,"phoneNumber":"123"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.phoneNumber").exists());

        String appointmentJson = objectMapper.createObjectNode()
                .put("patientId", 999999L)
                .put("doctorName", "Dr. Mehta")
                .put("appointmentDateTime", LocalDateTime.now().plusDays(1).withNano(0).toString())
                .toString();
        mockMvc.perform(post("/api/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(appointmentJson))
                .andExpect(status().isNotFound());
    }

    @Test
    void updatesAndDeletesPatient() throws Exception {
        MvcResult patientResult = mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Mira Shah","gender":"FEMALE","age":34,"phoneNumber":"9988776655"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        long patientId = readId(patientResult);

        mockMvc.perform(put("/api/patients/{id}", patientId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Mira Shah","gender":"FEMALE","age":35,"phoneNumber":"9988776655"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.age").value(35));

        mockMvc.perform(delete("/api/patients/{id}", patientId))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/patients/{id}", patientId))
                .andExpect(status().isNotFound());
    }

    private long readId(MvcResult result) throws Exception {
        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        return response.get("id").asLong();
    }
}
