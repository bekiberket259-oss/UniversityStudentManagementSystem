package com.university.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Publishes messages to named queues.
 * The calling thread never blocks indefinitely – a warning is logged if the queue is full.
 */
public class MessageProducer {

    private static final Logger logger = LoggerFactory.getLogger(MessageProducer.class);

    private MessageProducer() {}

    /**
     * Sends a message to the given queue. Non-blocking – if the queue is full,
     * the message is dropped and a warning is logged.
     *
     * @param queueName one of the constants from {@link QueueConfig}
     * @param message   the object to enqueue (should be serializable if using persistent queues)
     */
    public static void send(String queueName, Object message) {
        try {
            boolean accepted = QueueConfig.getQueue(queueName).offer(message);
            if (!accepted) {
                logger.warn("Queue '{}' is full – message dropped", queueName);
            } else {
                logger.debug("Message sent to '{}'", queueName);
            }
        } catch (Exception e) {
            logger.error("Failed to send message to queue '{}'", queueName, e);
        }
    }
}