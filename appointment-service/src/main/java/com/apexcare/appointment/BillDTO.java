package com.apexcare.appointment;

public class BillDTO {
    private Long appointmentId;
    private Long patientId;
    private String doctorName;
    private String specialty;
    private Double amount;
    private String consultationType;

    public BillDTO() {}

    public BillDTO(Long appointmentId, Long patientId, String doctorName, String specialty, Double amount, String consultationType) {
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.doctorName = doctorName;
        this.specialty = specialty;
        this.amount = amount;
        this.consultationType = consultationType;
    }

    public Long getAppointmentId() { return appointmentId; }
    public void setAppointmentId(Long appointmentId) { this.appointmentId = appointmentId; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getConsultationType() { return consultationType; }
    public void setConsultationType(String consultationType) { this.consultationType = consultationType; }
}