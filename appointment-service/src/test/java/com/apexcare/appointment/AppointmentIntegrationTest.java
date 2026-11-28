package com.apexcare.appointment;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class AppointmentIntegrationTest {

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @MockitoBean
    private PatientClient patientClient;

    @MockitoBean
    private BillingClient billingClient;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void bookAppointment_EndToEndIntegration_PersistsInPostgresAndReturns200() throws Exception {
        Doctor doctor = new Doctor();
        doctor.setName("Dr. Meera Krishnan");
        doctor.setSpecialty(Specialty.GENERAL_PHYSICIAN);
        doctor.setConsultationFee(500.0);
        doctor.setAvailable(true);
        Doctor savedDoctor = doctorRepository.save(doctor);

        PatientDTO mockPatient = new PatientDTO();
        mockPatient.setId(1L);
        mockPatient.setName("Priya Nair");
        when(patientClient.getPatientById(1L)).thenReturn(mockPatient);
        when(billingClient.generateBill(any(BillDTO.class))).thenReturn(new BillDTO());

        String bookingJson = """
                {
                  "patientId": 1,
                  "doctorId": %d,
                  "slotDate": "2026-12-15",
                  "slotTime": "11:00 AM",
                  "consultationType": "CLINICAL"
                }
                """.formatted(savedDoctor.getId());

        mockMvc.perform(post("/appointments/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("BOOKED"))
                .andExpect(jsonPath("$.doctorName").value("Dr. Meera Krishnan"))
                .andExpect(jsonPath("$.specialty").value("GENERAL_PHYSICIAN"));

        assertFalse(appointmentRepository.findByDoctorIdAndSlotDate(savedDoctor.getId(), "2026-12-15").isEmpty());

        mockMvc.perform(get("/appointments/doctors/available")
                        .param("specialty", "GENERAL_PHYSICIAN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Dr. Meera Krishnan"));
    }
}