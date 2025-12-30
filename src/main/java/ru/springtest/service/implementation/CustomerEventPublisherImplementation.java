package ru.springtest.service.implementation;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.kafka.support.SendResult;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ru.springtest.domain.CustomerEvent;
import ru.springtest.exception.EventPublishingException;
import ru.springtest.repository.CustomerEventRepository;
import ru.springtest.service.CustomerEventPublisher;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerEventPublisherImplementation implements CustomerEventPublisher {

    private final CustomerEventRepository repo;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Scheduled(fixedDelayString = "1000", initialDelayString = "2000")
    public void publish() {
        List<CustomerEvent> batch = lockAndMarkProcessing();
        for (CustomerEvent e : batch) {
            try {
                publishSingleEvent(e);
            } catch (Exception ex) {
                EventPublishingException wrappedEx = new EventPublishingException("Kafka unavailable for event " + e.getId(), ex);
                handleError(e, wrappedEx);
            }
        }
    }

    @Transactional
    public List<CustomerEvent> lockAndMarkProcessing() {
        List<CustomerEvent> batch = repo.lockNextBatchForPublish();
        batch.forEach(e -> e.setStatus(CustomerEvent.Status.PROCESSING));
        repo.saveAll(batch);
        return batch;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void publishSingleEvent(CustomerEvent e) throws Exception {
        Message<String> msg = buildKafkaMessage(e);
        kafkaTemplate.send(msg).get();
        markAsSent(e);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleError(CustomerEvent e, Exception ex) {
        int currentAttempts = e.getAttempts() == null ? 0 : e.getAttempts();
        int newAttempts = currentAttempts + 1;
        e.setAttempts(newAttempts);
        if (newAttempts >= 10) {
            try {
                sendToDlq(e, ex);
                markAsDead(e);
            } catch (Exception er) {
                EventPublishingException wrappedEx = new EventPublishingException("Kafka unavailable for event " + e.getId(), ex);
                handleError(e, wrappedEx);
            }
        } else {
            scheduleRetry(e, newAttempts);
        }
    }

    private void markAsSent(CustomerEvent e) {
        e.setStatus(CustomerEvent.Status.SENT);
        e.setSentAt(OffsetDateTime.now());
    }

    private void markAsDead(CustomerEvent e) {
        e.setStatus(CustomerEvent.Status.FAILED);
        e.setSentAt(OffsetDateTime.now());
    }

    private void scheduleRetry(CustomerEvent e, int attempts) {
        e.setStatus(CustomerEvent.Status.PENDING);
        e.setAvailableAt(OffsetDateTime.now().plusSeconds(Math.min(60, 2L * attempts)));
    }

    private void sendToDlq(CustomerEvent e, Exception ex) throws ExecutionException, InterruptedException {
        MessageBuilder<String> builder = MessageBuilder
                .withPayload(e.getPayload())
                .setHeader(KafkaHeaders.TOPIC, e.getTopic() + ".dlq-topic")
                .setHeader("x-event-id", String.valueOf(e.getEventId()))
                .setHeader("x-original-topic", e.getTopic())
                .setHeader("x-error-message", ex.getMessage());
        if (ex.getClass() != null) {
            builder.setHeader("x-error-class", ex.getClass().getSimpleName());
        }
        kafkaTemplate.send(builder.build()).get();
    }

    public Message<String> buildKafkaMessage(CustomerEvent e) throws JsonProcessingException {
        MessageBuilder<String> b = MessageBuilder.withPayload(e.getPayload())
                .setHeader(KafkaHeaders.TOPIC, e.getTopic());
        if (e.getMessageKey() != null) {
            b.setHeader(KafkaHeaders.KEY, e.getMessageKey());
        }
        if (e.getHeaders() != null) {
            Map<String, Object> headers = objectMapper.readValue(e.getHeaders(), new TypeReference<>() {});
            for (Map.Entry<String, Object> entry : headers.entrySet()) {
                b.setHeader(entry.getKey(), entry.getValue().toString().getBytes(StandardCharsets.UTF_8));
            }
        }
        return b.build();
    }
}
