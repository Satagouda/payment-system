package com.community.transactionservice;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService service;

    @PostMapping
    public Transaction transfer(@RequestBody Transaction transaction) {
        return service.transfer(transaction);
    }
}