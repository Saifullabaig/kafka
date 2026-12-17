package com.example.kafkahelloworldconsumer.model;

/**
 * Consumer-side view of the JSON published by kafka-hello-world-producer. Only the JSON field
 * names must match; this class is deliberately independent of the producer's model.
 *
 * @param name user name
 * @param age  user age
 */
public record User(String name, int age) {
}
