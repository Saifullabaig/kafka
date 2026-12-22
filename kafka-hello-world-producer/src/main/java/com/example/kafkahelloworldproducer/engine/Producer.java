package com.example.kafkahelloworldproducer.engine;

import com.example.kafkahelloworldproducer.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * Publishes {@link User} records to the {@code users} topic using Boot's auto-configured
 * {@link KafkaTemplate} (value serializer: JSON, see application.properties).
 */
@Service
public class Producer {

    private static final Logger log = LoggerFactory.getLogger(Producer.class);

    public static final String TOPIC = "users";

    private final KafkaTemplate<String, User> kafkaTemplate;

    public Producer(KafkaTemplate<String, User> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Sends asynchronously; the returned future is not awaited, so a failure after the record
     * is handed over is only logged. If no broker can be reached, {@code send} itself blocks
     * for up to {@code max.block.ms} and then throws, which the caller sees as an HTTP 500.
     */
    public void sendMessage(User user) {
        log.debug("Publishing user {} to topic {}", user, TOPIC);
        kafkaTemplate.send(TOPIC, user).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish record to topic {}", TOPIC, ex);
            }
        });
    }
}
