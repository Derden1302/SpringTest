package ru.springtest.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "customer_events")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class CustomerEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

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
    private int attempts;

    @Column(name="created_at", nullable=false)
    private OffsetDateTime createdAt;

    @Column(name="available_at", nullable=false)
    private OffsetDateTime availableAt;

    @Column(name="sent_at")
    private OffsetDateTime sentAt;

    public enum Status { PENDING, SENT, FAILED }

    @PrePersist
    void prePersist() {
        if (eventId == null) eventId = UUID.randomUUID();
        if (status == null) status = Status.PENDING;
        if (createdAt == null) createdAt = OffsetDateTime.now();
        if (availableAt == null) availableAt = OffsetDateTime.now();
    }
}
