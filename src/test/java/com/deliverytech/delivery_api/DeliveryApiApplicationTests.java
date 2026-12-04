package com.deliverytech.delivery_api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@SpringBootTest(properties = "jwt.secret=fake-test-key-with-at-least-32-bytes!!!!!!")
class DeliveryApiApplicationTests {

	@Test
	void contextLoads() {
	}

}
