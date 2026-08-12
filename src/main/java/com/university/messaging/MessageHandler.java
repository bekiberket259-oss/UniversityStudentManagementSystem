package com.university.messaging;

/**
 * Callback for processing a message retrieved from a queue.
 */
@FunctionalInterface
public interface MessageHandler {
    void handle(Object message);
}