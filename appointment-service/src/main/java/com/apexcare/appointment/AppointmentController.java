package com.apexcare.appointment;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientClient patientClient;
    private final BillingClient billingClient;

    @Value("${server.port}")
    private String serverPort;

    public AppointmentController(AppointmentRepository appointmentRepository,
                                 DoctorRepository doctorRepository,
                                 PatientClient patientClient,
                                 BillingClient billingClient) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientClient = patientClient;
        this.billingClient = billingClient;
    }

    // Add a specialist to the hospital
    @PostMapping("/doctors")
    public Doctor addDoctor(@RequestBody Doctor doctor) {
        doctor.setId(null);
        return doctorRepository.save(doctor);
    }

    // List all available specialists or filter by specialty
    @GetMapping("/doctors/available")
    public List<Doctor> getAvailableDoctors(@RequestParam(required = false) Specialty specialty) {
        System.out.println(">>> Request handled by APPOINTMENT-SERVICE running on port: " + serverPort);
        if (specialty != null) {
            return doctorRepository.findBySpecialtyAndAvailableTrue(specialty);
        }
        return doctorRepository.findByAvailableTrue();
    }

    // Check booked slots for a doctor on a given date
    @GetMapping("/doctors/{doctorId}/booked-slots")
    public List<Appointment> getBookedSlots(@PathVariable Long doctorId, @RequestParam String slotDate) {
        return appointmentRepository.findByDoctorIdAndSlotDate(doctorId, slotDate);
    }

    // Book consultation slot & auto-generate tax-compliant bill
    @PostMapping("/book")
    public ResponseEntity<?> bookAppointment(@RequestBody Appointment appointment) {
        System.out.println(">>> Booking handled by APPOINTMENT-SERVICE running on port: " + serverPort);
        // 1. Verify Patient exists via Patient Service
        try {
            PatientDTO patient = patientClient.getPatientById(appointment.getPatientId());
            if (patient == null) {
                return ResponseEntity.badRequest().body("Patient not found with ID: " + appointment.getPatientId());
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Patient verification failed: " + e.getMessage());
        }

        // 2. Verify Specialist exists and is available
        Optional<Doctor> doctorOpt = doctorRepository.findById(appointment.getDoctorId());
        if (doctorOpt.isEmpty() || !doctorOpt.get().isAvailable()) {
            return ResponseEntity.badRequest().body("Selected specialist is unavailable or does not exist.");
        }
        Doctor doctor = doctorOpt.get();

        // 3. Prevent overlapping bookings for the same doctor, date, and time slot
        Optional<Appointment> existing = appointmentRepository
                .findByDoctorIdAndSlotDateAndSlotTime(doctor.getId(), appointment.getSlotDate(), appointment.getSlotTime());
        if (existing.isPresent()) {
            return ResponseEntity.badRequest().body("Slot conflict: " + doctor.getName()
                    + " is already booked on " + appointment.getSlotDate() + " at " + appointment.getSlotTime());
        }

        // 4. Populate specialist details & save appointment
        appointment.setId(null);
        appointment.setDoctorName(doctor.getName());
        appointment.setSpecialty(doctor.getSpecialty());
        if (appointment.getConsultationType() == null || appointment.getConsultationType().isBlank()) {
            appointment.setConsultationType("CLINICAL");
        }
        appointment.setStatus("BOOKED");
        Appointment saved = appointmentRepository.save(appointment);

        // 5. Trigger automated GST-compliant bill generation via Billing Service
        BillDTO billPayload = new BillDTO(
                saved.getId(),
                saved.getPatientId(),
                doctor.getName(),
                doctor.getSpecialty().name(),
                doctor.getConsultationFee(),
                saved.getConsultationType()
        );
        billingClient.generateBill(billPayload);

        return ResponseEntity.ok(saved);
    }

    @GetMapping
    public List<Appointment> getAllAppointments() {
        System.out.println(">>> Request handled by APPOINTMENT-SERVICE running on port: " + serverPort);
        return appointmentRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Appointment> getAppointmentById(@PathVariable Long id) {
        return appointmentRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}