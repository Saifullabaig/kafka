package com.example.kafkahelloworldproducer;

import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.kafkahelloworldproducer.controller.KafkaController;
import com.example.kafkahelloworldproducer.engine.Producer;
import com.example.kafkahelloworldproducer.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Web-layer test of {@link KafkaController} with the producer mocked out.
 */
@WebMvcTest(KafkaController.class)
class KafkaControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private Producer producer;

	@Test
	void publishHandsUserToProducerAndEchoesIt() throws Exception {
		mockMvc.perform(post("/kafka/publish")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"Alice\",\"age\":30}"))
				.andExpect(status().isOk())
				.andExpect(content().json("{\"name\":\"Alice\",\"age\":30}"));

		verify(producer).sendMessage(new User("Alice", 30));
	}
}
