package com.community.paymentservice.service;

import com.community.transactionservice.exception.GlobalException;
import com.community.paymentservice.KafkaProducer;
import com.community.paymentservice.dto.TransferRequest;
import com.community.paymentservice.entity.IdempotencyRecord;
import com.community.paymentservice.entity.Transaction;
import com.community.paymentservice.entity.Wallet;
import com.community.paymentservice.repo.IdempotencyRepository;
import com.community.paymentservice.repo.TransactionRepository;
import com.community.paymentservice.repo.WalletRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.hibernate.resource.transaction.spi.TransactionStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TransactionService {

    private final WalletRepository walletRepo;
    private final TransactionRepository transactionRepo;
    private final IdempotencyRepository idempotencyRepo;
    private final KafkaProducer kafkaProducer;

    private static final double COMMISSION_PERCENT = 0.02;

    public Transaction transfer(TransferRequest request) {

        // Idempotency check
        if (idempotencyRepo.existsById(request.getRequestId())) {
            throw new GlobalException("Duplicate request");
        }

        Wallet from = walletRepo.findById(request.getFromWalletId())
                .orElseThrow(() -> new GlobalException("Sender not found"));

        Wallet to = walletRepo.findById(request.getToWalletId())
                .orElseThrow(() -> new GlobalException("Receiver not found"));

        if (from.getBalance() < request.getAmount()) {
            throw new GlobalException("Insufficient balance");
        }

        double commission = request.getAmount() * COMMISSION_PERCENT;

        from.setBalance(from.getBalance() - request.getAmount());
        to.setBalance(to.getBalance() + (request.getAmount() - commission));

        Transaction tx = new Transaction();
        tx.setFromWalletId(from.getId());
        tx.setToWalletId(to.getId());
        tx.setAmount(request.getAmount());
        tx.setCommission(commission);
        tx.setStatus(TransactionStatus.ACTIVE);

        walletRepo.save(from);
        walletRepo.save(to);
        transactionRepo.save(tx);

        kafkaProducer.send("Transaction completed: " + tx.getId());

        // Save idempotency
        IdempotencyRecord record = new IdempotencyRecord();
        record.setRequestId(request.getRequestId());
        record.setResponse("SUCCESS");
        idempotencyRepo.save(record);

        return tx;
    }

    public List<Transaction> history(Long walletId) {
        return transactionRepo.findByFromWalletIdOrToWalletId(walletId, walletId);
    }
}