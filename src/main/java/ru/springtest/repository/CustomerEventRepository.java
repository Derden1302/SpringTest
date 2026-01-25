package ru.springtest.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.springtest.domain.CustomerEvent;

import java.util.List;

public interface CustomerEventRepository extends JpaRepository<CustomerEvent, Long> {

    @Query(value = """
        select * from customer_events
        where status = 'PENDING' and available_at <= now()
        order by created_at        
        limit 100
        for update skip locked
        """, nativeQuery = true)
    List<CustomerEvent> lockNextBatchForPublish();
}
