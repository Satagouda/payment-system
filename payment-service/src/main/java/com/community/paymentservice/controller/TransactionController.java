package com.community.paymentservice.controller;

import com.community.paymentservice.dto.TransferRequest;
import com.community.paymentservice.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService service;

    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@Valid @RequestBody TransferRequest request) {
        return ResponseEntity.ok(service.transfer(request));
    }

    @GetMapping("/history/{walletId}")
    public ResponseEntity<?> history(@PathVariable("walletId") Long walletId) {
        return ResponseEntity.ok(service.history(walletId));
    }
}