package com.apexcare.appointment;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BillingContractTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    @SuppressWarnings("unchecked")
    void verifyBillingServiceContractSchema() throws Exception {
        BillDTO consumerPayload = new BillDTO(
                101L,
                1L,
                "Dr. Ananya Rao",
                "DERMATOLOGIST",
                800.0,
                "COSMETIC"
        );

        String contractJson = objectMapper.writeValueAsString(consumerPayload);
        Map<String, Object> contractFields = objectMapper.readValue(contractJson, Map.class);

        assertEquals(6, contractFields.size());
        assertEquals(101, ((Number) contractFields.get("appointmentId")).longValue());
        assertEquals(1, ((Number) contractFields.get("patientId")).longValue());
        assertEquals("Dr. Ananya Rao", contractFields.get("doctorName"));
        assertEquals("DERMATOLOGIST", contractFields.get("specialty"));
        assertEquals(800.0, ((Number) contractFields.get("amount")).doubleValue());
        assertEquals("COSMETIC", contractFields.get("consultationType"));
    }
}