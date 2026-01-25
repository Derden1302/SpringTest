package ru.springtest.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.springtest.domain.CustomerEvent;
import ru.springtest.repository.CustomerEventRepository;

import java.util.Map;
import java.util.UUID;


public interface CustomerEventService {
    void saveCustomerAccountCreatedEvent(String topic, String key, Object payloadDto);
    CustomerEvent createEvent(String topic, String payload, String key, String headers, UUID eventId);
}
