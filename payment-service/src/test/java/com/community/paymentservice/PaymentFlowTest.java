package com.community.paymentservice;

import com.community.paymentservice.entity.Wallet; // Ensure this matches your entity path
import com.community.paymentservice.repo.IdempotencyRepository;
import com.community.paymentservice.repo.TransactionRepository;
import com.community.paymentservice.repo.WalletRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.Base64;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "eureka.client.enabled=false")
@AutoConfigureMockMvc
@EnableAutoConfiguration(exclude = {DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class})
class PaymentFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private WalletRepository walletRepository;
    @MockBean private TransactionRepository transactionRepository;
    @MockBean private IdempotencyRepository idempotencyRepository;

    @Test
    void fullPaymentFlow() throws Exception {
        String auth = Base64.getEncoder().encodeToString("user:password".getBytes());

        // --- STUBBING START ---
        // 1. Setup fake wallets
        Wallet aliceWallet = new Wallet();
        aliceWallet.setId(1L);
        aliceWallet.setUserName("Alice");
        aliceWallet.setBalance(0.0);

        Wallet bobWallet = new Wallet();
        bobWallet.setId(2L);
        bobWallet.setUserName("Bob");
        bobWallet.setBalance(0.0);

        // 2. Tell the mock what to return when findById is called
        when(walletRepository.findById(1L)).thenReturn(Optional.of(aliceWallet));
        when(walletRepository.findById(2L)).thenReturn(Optional.of(bobWallet));

        // 3. Handle the save method (return whatever is passed in)
        when(walletRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // 4. Handle Idempotency check (Step 4 of the flow)
        when(idempotencyRepository.existsById("req-123"))
                .thenReturn(false) // First time
                .thenReturn(true);  // Second time (duplicate)

        // 5. Handle History check
        when(transactionRepository.findByFromWalletIdOrToWalletId(1L, 1L)).thenReturn(new ArrayList<>());
        // --- STUBBING END ---

        // 1. CREATE WALLET 1
        mockMvc.perform(post("/wallets")
                        .header("Authorization", "Basic " + auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"userName\": \"Alice\" }"))
                .andExpect(status().isOk());

        // 2. CREATE WALLET 2
        mockMvc.perform(post("/wallets")
                        .header("Authorization", "Basic " + auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"userName\": \"Bob\" }"))
                .andExpect(status().isOk());

        // 3. TOP UP
        mockMvc.perform(post("/wallets/1/topup?amount=200")
                        .header("Authorization", "Basic " + auth))
                .andExpect(status().isOk());

        // 4. TRANSFER
        String transferJson = """
        {
          "fromWalletId": 1,
          "toWalletId": 2,
          "amount": 100,
          "requestId": "req-123"
        }
        """;

        mockMvc.perform(post("/transactions/transfer")
                        .header("Authorization", "Basic " + auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferJson))
                .andExpect(status().isOk());

        // 5. DUPLICATE (IDEMPOTENCY)
        mockMvc.perform(post("/transactions/transfer")
                        .header("Authorization", "Basic " + auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferJson))
                .andExpect(status().isBadRequest());

        // 6. HISTORY
        mockMvc.perform(get("/transactions/history/1")
                        .header("Authorization", "Basic " + auth))
                .andExpect(status().isOk());
    }
}