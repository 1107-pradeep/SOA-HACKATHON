package com.apexcare.appointment;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentControllerTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private PatientClient patientClient;

    @Mock
    private BillingClient billingClient;

    @InjectMocks
    private AppointmentController appointmentController;

    @Test
    void bookAppointment_Success_GeneratesBill() {
        PatientDTO patient = new PatientDTO();
        patient.setId(1L);
        patient.setName("Priya Nair");

        Doctor doctor = new Doctor();
        doctor.setId(1L);
        doctor.setName("Dr. Ananya Rao");
        doctor.setSpecialty(Specialty.DERMATOLOGIST);
        doctor.setConsultationFee(800.0);
        doctor.setAvailable(true);

        Appointment request = new Appointment();
        request.setPatientId(1L);
        request.setDoctorId(1L);
        request.setSlotDate("2026-12-05");
        request.setSlotTime("10:30 AM");
        request.setConsultationType("CLINICAL");

        when(patientClient.getPatientById(1L)).thenReturn(patient);
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.findByDoctorIdAndSlotDateAndSlotTime(1L, "2026-12-05", "10:30 AM"))
                .thenReturn(Optional.empty());
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(i -> {
            Appointment a = i.getArgument(0);
            a.setId(10L);
            return a;
        });

        ResponseEntity<?> response = appointmentController.bookAppointment(request);

        assertEquals(200, response.getStatusCode().value());
        verify(billingClient, times(1)).generateBill(any(BillDTO.class));
    }

    @Test
    void bookAppointment_SlotConflict_ReturnsBadRequest() {
        PatientDTO patient = new PatientDTO();
        patient.setId(1L);

        Doctor doctor = new Doctor();
        doctor.setId(1L);
        doctor.setName("Dr. Ananya Rao");
        doctor.setAvailable(true);

        Appointment request = new Appointment();
        request.setPatientId(1L);
        request.setDoctorId(1L);
        request.setSlotDate("2026-12-05");
        request.setSlotTime("10:30 AM");

        when(patientClient.getPatientById(1L)).thenReturn(patient);
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(appointmentRepository.findByDoctorIdAndSlotDateAndSlotTime(1L, "2026-12-05", "10:30 AM"))
                .thenReturn(Optional.of(new Appointment()));

        ResponseEntity<?> response = appointmentController.bookAppointment(request);

        assertEquals(400, response.getStatusCode().value());
        verify(billingClient, never()).generateBill(any());
    }
}