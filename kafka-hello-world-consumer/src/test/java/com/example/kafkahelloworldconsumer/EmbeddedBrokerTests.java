package com.example.kafkahelloworldconsumer;

import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import com.example.kafkahelloworldconsumer.engine.Consumer;
import com.example.kafkahelloworldconsumer.model.User;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

/**
 * Runs the real listener, with the settings from application.properties, against an in-process
 * KRaft broker. The JSON is the exact text that kafka-hello-world-producer's
 * EmbeddedBrokerTests asserts on the topic, so the two tests cover both halves of the path.
 */
@SpringBootTest
@EmbeddedKafka(topics = Consumer.TOPIC, partitions = 1, bootstrapServersProperty = "spring.kafka.bootstrap-servers")
@DirtiesContext
class EmbeddedBrokerTests {

	@Autowired
	private EmbeddedKafkaBroker broker;

	@MockitoSpyBean
	private Consumer consumer;

	@Test
	void producerJsonReachesListenerAndMalformedRecordIsSkipped() throws Exception {
		try (var producer = new KafkaProducer<>(
				Map.<String, Object>of("bootstrap.servers", broker.getBrokersAsString()),
				new StringSerializer(), new StringSerializer())) {
			producer.send(new ProducerRecord<>(Consumer.TOPIC, "not json")).get(10, TimeUnit.SECONDS);
			producer.send(new ProducerRecord<>(Consumer.TOPIC, "{\"name\":\"Alice\",\"age\":30}"))
					.get(10, TimeUnit.SECONDS);
		}

		verify(consumer, timeout(20_000)).consume(new User("Alice", 30));
		verifyNoMoreInteractions(consumer);
	}
}
