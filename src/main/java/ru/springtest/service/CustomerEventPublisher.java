package ru.springtest.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.springtest.domain.CustomerEvent;
import ru.springtest.repository.CustomerEventRepository;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

public interface CustomerEventPublisher {
    void publish();
    List<CustomerEvent> lockAndMarkProcessing();
    Message<String> buildKafkaMessage(CustomerEvent e) throws JsonProcessingException;
    void publishSingleEvent(CustomerEvent e) throws Exception;
    void handleError(CustomerEvent e, Exception ex);

}
