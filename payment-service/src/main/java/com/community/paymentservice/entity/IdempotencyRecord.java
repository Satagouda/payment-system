package com.community.paymentservice.entity;

import jakarta.persistence.Entity;
import lombok.Data;
import org.springframework.data.annotation.Id;

@Entity
@Data
public class IdempotencyRecord {

    @Id
    private String requestId;

    private String response;
}
