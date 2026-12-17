package com.example.kafkahelloworldproducer;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;

/**
 * Loads the full context (creating the KafkaTemplate does not connect to a broker).
 */
@SpringBootTest
class KafkaHelloWorldProducerApplicationTests {

	@Autowired
	private KafkaProperties kafkaProperties;

	@Test
	void producerIsConfiguredForJsonWithoutTypeHeaders() {
		assertThat(kafkaProperties.getBootstrapServers()).containsExactly("localhost:9092");
		assertThat(kafkaProperties.getProducer().getValueSerializer()).isEqualTo(JacksonJsonSerializer.class);
		assertThat(kafkaProperties.getProducer().getProperties()).containsEntry("spring.json.add.type.headers", "false");
	}
}
