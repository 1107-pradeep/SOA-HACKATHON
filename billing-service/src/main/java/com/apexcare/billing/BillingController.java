package com.apexcare.billing;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/bills")
public class BillingController {

    private final BillRepository billRepository;

    public BillingController(BillRepository billRepository) {
        this.billRepository = billRepository;
    }

    @PostMapping("/generate")
    public Bill generateBill(@RequestBody Bill bill) {
        double baseFee = bill.getAmount() != null ? bill.getAmount() : 500.0;
        String type = bill.getConsultationType() != null ? bill.getConsultationType() : "CLINICAL";

        bill.setId(null);
        bill.setAmount(baseFee);
        bill.setConsultationType(type.toUpperCase());
        bill.setSacCode("999312"); // SAC for specialist/clinical consultation services

        if ("COSMETIC".equalsIgnoreCase(type)) {
            // Non-therapeutic aesthetic/cosmetic procedure -> 18% GST (9% CGST + 9% SGST)
            double totalGst = Math.round((baseFee * 0.18) * 100.0) / 100.0;
            double halfGst = Math.round((totalGst / 2.0) * 100.0) / 100.0;

            bill.setGstRate(18.0);
            bill.setCgstAmount(halfGst);
            bill.setSgstAmount(halfGst);
            bill.setTax(totalGst);
            bill.setTotalAmount(baseFee + totalGst);
            bill.setTaxNote("Taxable @ 18% GST (9% CGST + 9% SGST) - Cosmetic/Aesthetic Procedure");
        } else {
            // Clinical healthcare consultation -> 0% GST (Exempt)
            bill.setGstRate(0.0);
            bill.setCgstAmount(0.0);
            bill.setSgstAmount(0.0);
            bill.setTax(0.0);
            bill.setTotalAmount(baseFee);
            bill.setTaxNote("0% GST - Healthcare Services Exempt u/s Entry 74, Notification 12/2017-CT(R)");
        }

        bill.setPaymentStatus("PENDING");
        bill.setBilledAt(LocalDateTime.now());

        Bill saved = billRepository.save(bill);
        saved.setInvoiceNumber(String.format("INV-APX-2026-%04d", saved.getId()));
        return billRepository.save(saved);
    }

    @GetMapping
    public List<Bill> getAllBills() {
        return billRepository.findAll();
    }

    @GetMapping("/patient/{patientId}")
    public List<Bill> getBillsByPatient(@PathVariable Long patientId) {
        return billRepository.findByPatientId(patientId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Bill> getBillById(@PathVariable Long id) {
        return billRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Bill> updateBillStatus(@PathVariable Long id, @RequestBody Bill updatedBill) {
        return billRepository.findById(id).map(existingBill -> {
            if (updatedBill.getPaymentStatus() != null) {
                existingBill.setPaymentStatus(updatedBill.getPaymentStatus());
            }
            return ResponseEntity.ok(billRepository.save(existingBill));
        }).orElse(ResponseEntity.notFound().build());
    }
}