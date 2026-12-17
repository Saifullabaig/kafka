package com.example.kafkahelloworldconsumer;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.test.context.ActiveProfiles;

/**
 * Loads the context with listener auto-startup disabled (no broker required) and checks the
 * consumer configuration.
 */
@SpringBootTest
@ActiveProfiles("test")
class KafkaHelloWorldConsumerApplicationTests {

	@Autowired
	private KafkaListenerEndpointRegistry registry;

	@Autowired
	private KafkaProperties kafkaProperties;

	@Test
	void listenerIsRegisteredButNotStarted() {
		assertThat(registry.getListenerContainers()).hasSize(1);
		assertThat(registry.getListenerContainers()).allSatisfy(c -> assertThat(c.isRunning()).isFalse());
	}

	@Test
	void bootstrapServersHaveNoHttpScheme() {
		assertThat(kafkaProperties.getBootstrapServers()).containsExactly("localhost:9092");
	}

	@Test
	void trustedPackagesAreRestrictedToOwnModel() {
		assertThat(kafkaProperties.getConsumer().getProperties())
				.containsEntry("spring.json.trusted.packages", "com.example.kafkahelloworldconsumer.model")
				.containsEntry("spring.json.use.type.headers", "false");
	}
}
