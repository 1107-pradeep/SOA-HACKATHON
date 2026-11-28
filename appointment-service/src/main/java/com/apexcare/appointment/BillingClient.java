package com.apexcare.appointment;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "BILLING-SERVICE")
public interface BillingClient {
    @PostMapping("/bills/generate")
    BillDTO generateBill(@RequestBody BillDTO bill);
}
