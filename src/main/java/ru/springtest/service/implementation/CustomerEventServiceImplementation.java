package ru.springtest.service.implementation;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.springtest.domain.CustomerEvent;
import ru.springtest.repository.CustomerEventRepository;
import ru.springtest.service.CustomerEventService;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerEventServiceImplementation implements CustomerEventService {

    private final CustomerEventRepository repo;
    private final ObjectMapper objectMapper;

    public void saveCustomerAccountCreatedEvent(String topic, String key, Object payloadDto) {
        UUID eventId = UUID.randomUUID();
        String payloadJson;
        String headersJson;
        try {
            payloadJson = objectMapper.writeValueAsString(payloadDto);
            headersJson = objectMapper.writeValueAsString(Map.of(
                    "x-event-id", eventId.toString(),
                    "x-event-type", "CUSTOMER_ACCOUNT_FETCHED"
            ));
        } catch (Exception e) {
            throw new IllegalStateException("Cannot serialize outbox payload/headers", e);
        }
        createEvent(topic, payloadJson, key, headersJson,  eventId);
    }

    @Transactional
    public CustomerEvent createEvent(String topic, String payload, String key, String headers, UUID eventId) {
        OffsetDateTime now = OffsetDateTime.now();
        CustomerEvent event = CustomerEvent.builder()
                .eventId(eventId)
                .topic(topic)
                .payload(payload)
                .messageKey(key)
                .headers(headers)
                .status(CustomerEvent.Status.PENDING)
                .createdAt(now)
                .availableAt(now)
                .attempts(0)
                .build();
        return repo.save(event);
    }

}
