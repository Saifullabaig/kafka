package com.example.kafkahelloworldconsumer.engine;

import com.example.kafkahelloworldconsumer.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * Listens to the {@code users} topic.
 *
 * <p>The {@code groupId} on the annotation overrides {@code spring.kafka.consumer.group-id};
 * each consumer group receives its own copy of every record. Record contents are logged at
 * DEBUG only so user data does not end up in INFO logs.
 */
@Service
public class Consumer {

    private static final Logger log = LoggerFactory.getLogger(Consumer.class);

    public static final String TOPIC = "users";

    @KafkaListener(topics = TOPIC, groupId = "group_id")
    public void consume(User user) {
        log.info("Received record from topic {}", TOPIC);
        log.debug("User payload: {}", user);
    }
}
