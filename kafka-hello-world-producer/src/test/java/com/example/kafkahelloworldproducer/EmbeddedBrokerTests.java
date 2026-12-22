package com.example.kafkahelloworldproducer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.kafkahelloworldproducer.engine.Producer;
import java.time.Duration;
import java.util.Map;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Publishes through the REST endpoint to an in-process KRaft broker and reads the raw record
 * back. The consumer modules' EmbeddedBrokerTests feed this same JSON to their listeners.
 */
// The broker address is only mapped for this context. Letting @EmbeddedKafka set
// spring.kafka.bootstrap-servers would change it JVM-wide and break tests that run later.
@SpringBootTest(properties = "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}")
@AutoConfigureMockMvc
@EmbeddedKafka(topics = Producer.TOPIC, partitions = 1, bootstrapServersProperty = "spring.embedded.kafka.brokers")
@DirtiesContext
class EmbeddedBrokerTests {

	@Autowired
	private EmbeddedKafkaBroker broker;

	@Autowired
	private MockMvc mockMvc;

	@Test
	void postedUserIsWrittenToTopicAsPlainJson() throws Exception {
		mockMvc.perform(post("/kafka/publish")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"Alice\",\"age\":30}"))
				.andExpect(status().isOk());

		try (var consumer = new KafkaConsumer<>(
				Map.<String, Object>of("bootstrap.servers", broker.getBrokersAsString(),
						"group.id", "test", "auto.offset.reset", "earliest"),
				new StringDeserializer(), new StringDeserializer())) {
			broker.consumeFromAnEmbeddedTopic(consumer, Producer.TOPIC);
			ConsumerRecord<String, String> record =
					KafkaTestUtils.getSingleRecord(consumer, Producer.TOPIC, Duration.ofSeconds(20));

			assertThat(record.value()).isEqualTo("{\"name\":\"Alice\",\"age\":30}");
			assertThat(record.headers()).isEmpty();
		}
	}
}
