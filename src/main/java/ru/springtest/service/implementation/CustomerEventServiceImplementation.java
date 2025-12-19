package ru.springtest.service.implementation;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.springtest.domain.CustomerEvent;
import ru.springtest.repository.CustomerEventRepository;
import ru.springtest.service.CustomerEventService;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerEventServiceImplementation implements CustomerEventService {

    private final CustomerEventRepository repo;
    private final ObjectMapper objectMapper;

    @Transactional
    public void saveCustomerAccountFetchedEvent(String topic, String key, Object payloadDto) {
        UUID eventId = UUID.randomUUID();
        System.out.println("test2");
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
        CustomerEvent event = CustomerEvent.builder()
                .eventId(eventId)
                .topic(topic)
                .messageKey(key)
                .payload(payloadJson)
                .headers(headersJson)
                .status(CustomerEvent.Status.PENDING)
                .attempts(0)
                .build();
        repo.save(event);
    }
}
