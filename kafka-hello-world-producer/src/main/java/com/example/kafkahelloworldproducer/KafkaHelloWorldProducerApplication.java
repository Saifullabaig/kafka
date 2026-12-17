package com.example.kafkahelloworldproducer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Kafka producer demo: {@code POST /kafka/publish} accepts a JSON {@code User} and
 * {@link com.example.kafkahelloworldproducer.engine.Producer} publishes it to the
 * {@code users} topic, where the two consumer modules pick it up.
 *
 * <p>The HTTP endpoint is unauthenticated, so the server binds to 127.0.0.1 by default
 * ({@code SERVER_ADDRESS} overrides it).
 */
@SpringBootApplication
public class KafkaHelloWorldProducerApplication {

	public static void main(String[] args) {
		SpringApplication.run(KafkaHelloWorldProducerApplication.class, args);
	}
}
