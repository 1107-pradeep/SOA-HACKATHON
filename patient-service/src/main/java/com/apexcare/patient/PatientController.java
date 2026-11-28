package com.apexcare.patient;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/patients")
public class PatientController {

    private final PatientRepository patientRepository;

    @Value("${server.port}")
    private String serverPort;

    public PatientController(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @PostMapping
    public Patient createPatient(@RequestBody Patient patient) {
        patient.setId(null);
        patient.setRegisteredAt(LocalDateTime.now());
        Patient saved = patientRepository.save(patient);
        saved.setUhid(String.format("APX-2026-%04d", saved.getId()));
        return patientRepository.save(saved);
    }

    @GetMapping
    public List<Patient> getAllPatients() {
        System.out.println(">>> Request handled by PATIENT-SERVICE running on port: " + serverPort);
        return patientRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Patient> getPatientById(@PathVariable Long id) {
        return patientRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Patient> updatePatient(@PathVariable Long id, @RequestBody Patient updatedPatient) {
        return patientRepository.findById(id).map(existingPatient -> {
            existingPatient.setName(updatedPatient.getName());
            existingPatient.setAge(updatedPatient.getAge());
            existingPatient.setGender(updatedPatient.getGender());
            existingPatient.setMobileNumber(updatedPatient.getMobileNumber());
            existingPatient.setEmail(updatedPatient.getEmail());
            existingPatient.setAddress(updatedPatient.getAddress());
            return ResponseEntity.ok(patientRepository.save(existingPatient));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePatient(@PathVariable Long id) {
        if (patientRepository.existsById(id)) {
            patientRepository.deleteById(id);
            return ResponseEntity.ok("Patient deleted successfully");
        }
        return ResponseEntity.notFound().build();
    }
}