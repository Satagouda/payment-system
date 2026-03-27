package com.community.paymentservice.service;

import com.community.transactionservice.exception.GlobalException;
import com.community.paymentservice.dto.WalletRequest;
import com.community.paymentservice.entity.Wallet;
import com.community.paymentservice.repo.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository repository;

    public Wallet create(WalletRequest request) {
        Wallet wallet = new Wallet();
        wallet.setUserName(request.getUserName());
        return repository.save(wallet);
    }

    public Wallet get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new GlobalException("Wallet not found"));
    }

    public Wallet topUp(Long id, double amount) {
        Wallet wallet = get(id);
        wallet.setBalance(wallet.getBalance() + amount);
        return repository.save(wallet);
    }
}
