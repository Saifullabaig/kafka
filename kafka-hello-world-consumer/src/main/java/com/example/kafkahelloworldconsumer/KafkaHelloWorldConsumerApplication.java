package com.example.kafkahelloworldconsumer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Kafka consumer demo: {@link com.example.kafkahelloworldconsumer.engine.Consumer} listens on the {@code users}
 * topic (consumer group {@code group_id}) and deserialises each JSON record into
 * {@link com.example.kafkahelloworldconsumer.model.User}.
 *
 * <p>Broker address comes from {@code KAFKA_BOOTSTRAP_SERVERS}; see application.properties for
 * the deserializer hardening (trusted packages, ignored type headers, poison-pill handling).
 */
@SpringBootApplication
public class KafkaHelloWorldConsumerApplication {

	public static void main(String[] args) {
		SpringApplication.run(KafkaHelloWorldConsumerApplication.class, args);
	}
}
