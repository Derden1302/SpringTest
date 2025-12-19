package ru.springtest.service.implementation;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.springtest.domain.CustomerEvent;
import ru.springtest.repository.CustomerEventRepository;
import ru.springtest.service.CustomerEventPublisher;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CustomerEventPublisherImplementation implements CustomerEventPublisher {

    private final CustomerEventRepository repo;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Scheduled(fixedDelayString = "1000", initialDelayString = "2000")
    @Transactional
    public void publish() {
        var batch = repo.lockNextBatchForPublish();
        for (CustomerEvent e : batch) {
            try {
                Message<String> msg = buildKafkaMessage(e);
                kafkaTemplate.send(msg);
                e.setStatus(CustomerEvent.Status.SENT);
                e.setSentAt(OffsetDateTime.now());
            } catch (Exception ex) {
                e.setAttempts(e.getAttempts() + 1);
                e.setAvailableAt(OffsetDateTime.now().plusSeconds(Math.min(60, 2L * e.getAttempts())));
                if (e.getAttempts() >= 10) {
                    e.setStatus(CustomerEvent.Status.FAILED);
                }
            }
        }
    }

    public Message<String> buildKafkaMessage(CustomerEvent e) throws JsonProcessingException {
        MessageBuilder<String> b = MessageBuilder.withPayload(e.getPayload())
                .setHeader(KafkaHeaders.TOPIC, e.getTopic());
        if (e.getMessageKey() != null) {
            b.setHeader(KafkaHeaders.KEY, e.getMessageKey());
        }
        if (e.getHeaders() != null) {
            Map<String, Object> headers = objectMapper.readValue(e.getHeaders(), new TypeReference<>() {});
            for (var entry : headers.entrySet()) {
                b.setHeader(entry.getKey(), entry.getValue().toString().getBytes(StandardCharsets.UTF_8));
            }
        }
        return b.build();
    }
}
