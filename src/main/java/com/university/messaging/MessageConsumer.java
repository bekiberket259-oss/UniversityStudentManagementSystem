package com.university.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Listens on a named queue and passes each message to a {@link MessageHandler}.
 * Call {@link #start()} to begin processing in a background thread.
 */
public class MessageConsumer {

    private static final Logger logger = LoggerFactory.getLogger(MessageConsumer.class);

    private final String queueName;
    private final MessageHandler handler;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private Future<?> future;
    private static final ExecutorService executor = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "msg-consumer-" + System.identityHashCode(r));
        t.setDaemon(true);
        return t;
    });

    /**
     * @param queueName the queue to poll
     * @param handler   called for each received message
     */
    public MessageConsumer(String queueName, MessageHandler handler) {
        this.queueName = queueName;
        this.handler = handler;
    }

    /**
     * Starts consuming messages. Safe to call multiple times – only the first call takes effect.
     */
    public synchronized void start() {
        if (running.compareAndSet(false, true)) {
            logger.info("Starting consumer for queue '{}'", queueName);
            future = executor.submit(this::pollLoop);
        }
    }

    /**
     * Stops the consumer gracefully. Messages already being processed will finish.
     */
    public void stop() {
        running.set(false);
        if (future != null) {
            future.cancel(true);
        }
    }

    private void pollLoop() {
        while (running.get()) {
            try {
                Object message = QueueConfig.getQueue(queueName).take(); // blocks if empty
                handler.handle(message);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;  // exit on shutdown
            } catch (Exception e) {
                logger.error("Error processing message from queue '{}'", queueName, e);
            }
        }
        logger.info("Consumer for queue '{}' stopped", queueName);
    }
}