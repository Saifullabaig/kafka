package com.example.kafkahelloworldproducer.controller;

import com.example.kafkahelloworldproducer.engine.Producer;
import com.example.kafkahelloworldproducer.model.User;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * HTTP entry point: {@code POST /kafka/publish} with a JSON body such as
 * {@code {"name":"Alice","age":30}}. The user is echoed back once handed to the producer.
 *
 * <p>The request body is no longer printed to stdout; logging happens in {@link Producer} at DEBUG.
 */
@RestController
@RequestMapping("/kafka")
public class KafkaController {

    private final Producer producer;

    public KafkaController(Producer producer) {
        this.producer = producer;
    }

    @PostMapping("/publish")
    public User sendMessageToKafkaTopic(@RequestBody User user) {
        producer.sendMessage(user);
        return user;
    }
}
