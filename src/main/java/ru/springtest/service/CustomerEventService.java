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
    public void saveCustomerAccountFetchedEvent(String topic, String key, Object payloadDto);
}
