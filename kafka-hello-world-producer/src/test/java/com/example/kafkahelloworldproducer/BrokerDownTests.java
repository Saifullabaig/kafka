package com.example.kafkahelloworldproducer;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTimeout;

import com.example.kafkahelloworldproducer.engine.Producer;
import com.example.kafkahelloworldproducer.model.User;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.KafkaException;

/**
 * Points the producer at a port nothing listens on, with the timeout from application.properties.
 */
@SpringBootTest(properties = "spring.kafka.bootstrap-servers=127.0.0.1:1")
class BrokerDownTests {

	@Autowired
	private Producer producer;

	@Test
	void sendFailsWithinSecondsWhenNoBrokerIsReachable() {
		assertTimeout(Duration.ofSeconds(15), () ->
				assertThatThrownBy(() -> producer.sendMessage(new User("Alice", 30)))
						.isInstanceOf(KafkaException.class));
	}
}
