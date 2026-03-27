package com.community.discoveryserver;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "eureka.client.enabled=false",         // COMPLETELY disable the client side
        "spring.cloud.discovery.enabled=false" // Disable discovery logic for the test
})
class DiscoveryServerApplicationTests {

    @Test
    void contextLoads() {
    }

}
