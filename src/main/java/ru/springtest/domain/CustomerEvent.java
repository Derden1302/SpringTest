package ru.springtest.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "customer_events")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name="id")
    private UUID id;

    @Column(name="event_id", nullable=false, updatable=false)
    private UUID eventId;

    @Column(name="topic", nullable=false)
    private String topic;

    @Column(name="message_key")
    private String messageKey;

    @Column(name="payload", nullable=false, columnDefinition = "text")
    private String payload;

    @Column(name="headers", columnDefinition = "text")
    private String headers;

    @Enumerated(EnumType.STRING)
    @Column(name="status", nullable=false)
    private Status status;

    @Column(name="attempts", nullable=false)
    private Integer attempts;

    @Column(name="created_at", nullable=false)
    private OffsetDateTime createdAt;

    @Column(name="available_at", nullable=false)
    private OffsetDateTime availableAt;

    @Column(name="sent_at")
    private OffsetDateTime sentAt;

    public enum Status { PENDING, SENT, FAILED, PROCESSING }

}
