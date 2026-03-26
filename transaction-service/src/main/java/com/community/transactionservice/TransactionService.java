package com.community.transactionservice;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository repository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public Transaction transfer(Transaction request) {

        // ✅ Idempotency check
        if (repository.findByTransactionId(request.getTransactionId()).isPresent()) {
            return repository.findByTransactionId(request.getTransactionId()).get();
        }

        request.setCreatedAt(LocalDateTime.now());

        Transaction saved = repository.save(request);

        // ✅ Kafka event (for recovery/logging)
        kafkaTemplate.send("transactions", "Transaction: " + saved.getId());

        return saved;
    }
}