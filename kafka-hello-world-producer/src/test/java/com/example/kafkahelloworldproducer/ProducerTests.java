package com.example.kafkahelloworldproducer;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.kafkahelloworldproducer.engine.Producer;
import com.example.kafkahelloworldproducer.model.User;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

/**
 * Unit test of {@link Producer} with a mocked {@link KafkaTemplate}.
 */
class ProducerTests {

	@Test
	@SuppressWarnings("unchecked")
	void sendsUserToUsersTopic() {
		KafkaTemplate<String, User> template = mock(KafkaTemplate.class);
		User user = new User("Bob", 41);
		when(template.send("users", user)).thenReturn(new CompletableFuture<SendResult<String, User>>());

		new Producer(template).sendMessage(user);

		verify(template).send("users", user);
	}
}
