
package com.example.rental.controller;

import com.example.rental.dto.SecurityDepositResponse;
import com.example.rental.dto.DepositTransactionResponse;
import com.example.rental.service.SecurityDepositService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/deposits")
@PreAuthorize("hasAuthority('LANDLORD')")
public class SecurityDepositController {

    private final SecurityDepositService depositService;

    public SecurityDepositController(
            SecurityDepositService depositService) {
        this.depositService = depositService;
    }

    @GetMapping("/lease/{leaseId}")
    public SecurityDepositResponse getByLease(
            @PathVariable Long leaseId) {
        return depositService.getByLease(leaseId);
    }

    @GetMapping("/{depositId}")
    public SecurityDepositResponse getById(
            @PathVariable Long depositId) {
        return depositService.getById(depositId);
    }

    @GetMapping("/{depositId}/transactions")
    public List<DepositTransactionResponse> getTransactions(
            @PathVariable Long depositId) {
        return depositService.getTransactions(depositId);
    }
}
