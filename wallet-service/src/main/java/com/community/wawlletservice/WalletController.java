package com.community.wawlletservice;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/wallet")
@RequiredArgsConstructor
public class WalletController {

    private final WalletRepository repository;

    @PostMapping("/create/{userId}")
    public Wallet createWallet(@PathVariable Long userId) {

        Wallet wallet = new Wallet();
        wallet.setUserId(userId);
        wallet.setBalance(0.0);

        return repository.save(wallet);
    }

    @PostMapping("/topup/{userId}")
    public Wallet topUp(@PathVariable Long userId,
                        @RequestParam Double amount) {

        Wallet wallet = repository.findByUserId(userId)
                .orElseThrow();

        wallet.setBalance(wallet.getBalance() + amount);

        return repository.save(wallet);
    }
}
