package com.community.paymentservice.controller;

import com.community.paymentservice.dto.WalletRequest;
import com.community.paymentservice.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/wallets")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService service;

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody WalletRequest request) {
        return ResponseEntity.ok(service.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable("id") Long id) {
        return ResponseEntity.ok(service.get(id));
    }

    @PostMapping("/{id}/topup")
    public ResponseEntity<?> topUp(@PathVariable("id") Long id, @RequestParam("amount") double amount) {
        return ResponseEntity.ok(service.topUp(id, amount));
    }
}