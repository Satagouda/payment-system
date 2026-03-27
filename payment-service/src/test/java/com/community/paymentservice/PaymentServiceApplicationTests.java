package com.community.paymentservice;

import com.community.paymentservice.repo.IdempotencyRepository;
import com.community.paymentservice.repo.TransactionRepository;
import com.community.paymentservice.repo.WalletRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

@SpringBootTest
@EnableAutoConfiguration(exclude = {DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class})
class PaymentServiceApplicationTests {
    @MockBean
    private WalletRepository walletRepository;
    @MockBean private TransactionRepository transactionRepository;
    @MockBean private IdempotencyRepository idempotencyRepository;

    @Test
    void contextLoads() {
    }

}
