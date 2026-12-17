package com.example.kafkahelloworldproducer.model;

/**
 * Payload accepted by the REST endpoint and published as JSON. Previously annotated with
 * {@code @Component}, which wrongly registered an empty User singleton in the context.
 *
 * @param name user name
 * @param age  user age
 */
public record User(String name, int age) {
}
