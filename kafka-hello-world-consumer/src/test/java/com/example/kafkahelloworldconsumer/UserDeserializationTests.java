package com.example.kafkahelloworldconsumer;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.kafkahelloworldconsumer.model.User;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.apache.kafka.common.header.internals.RecordHeaders;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;

/**
 * Uses the same deserializer settings as application.properties to show that producer JSON is
 * mapped to this module's User even when the producer's type header names another class.
 */
class UserDeserializationTests {

	@Test
	void producerTypeHeaderIsIgnoredAndDefaultTypeUsed() {
		try (JacksonJsonDeserializer<Object> deserializer = new JacksonJsonDeserializer<>()) {
			deserializer.configure(Map.of(
					"spring.json.value.default.type", User.class.getName(),
					"spring.json.use.type.headers", "false",
					"spring.json.trusted.packages", "com.example.kafkahelloworldconsumer.model"), false);

			RecordHeaders headers = new RecordHeaders();
			headers.add("__TypeId__", "com.example.kafkahelloworldproducer.model.User".getBytes(StandardCharsets.UTF_8));
			Object user = deserializer.deserialize("users", headers,
					"{\"name\":\"Alice\",\"age\":30}".getBytes(StandardCharsets.UTF_8));

			assertThat(user).isEqualTo(new User("Alice", 30));
		}
	}
}
