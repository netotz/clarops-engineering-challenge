package com.clara.challenge.features.event;

import com.clara.challenge.models.event.Event;
import com.clara.challenge.models.trace.Trace;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EventRepository extends JpaRepository<Event, Long> {

    Optional<Event> findFirstByTraceIdOrderByOccurredAtDescIdDesc(String traceId);

    @Modifying
    @Query(value = """
            INSERT INTO clarops_challenge_schema.traces (trace_id, status)
            VALUES (:traceId, 'STARTED')
            ON CONFLICT (trace_id) DO NOTHING
            """, nativeQuery = true)
    int insertTraceIfMissing(@Param("traceId") String traceId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Trace t where t.traceId = :traceId")
    Optional<Trace> findTraceForUpdate(@Param("traceId") String traceId);
}
