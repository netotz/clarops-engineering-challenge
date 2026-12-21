package com.clara.challenge.features.trace;

import com.clara.challenge.models.event.Event;
import com.clara.challenge.models.trace.Trace;
import com.clara.challenge.models.trace.TraceStatus;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TraceRepository extends JpaRepository<Trace, Long> {

    Optional<Trace> findByTraceId(String traceId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
            update Trace t
            set t.status = :expiredStatus, t.version = t.version + 1
            where t.id = :id and t.version = :version and t.status = :observedStatus
              and t.nextExpectedBefore <= :now
            """)
    int expireIfCurrent(
            @Param("id") Long id,
            @Param("version") long version,
            @Param("observedStatus") TraceStatus observedStatus,
            @Param("expiredStatus") TraceStatus expiredStatus,
            @Param("now") Instant now);

    @Query("select count(e) from Event e where e.traceId = :traceId")
    long countEventsByTraceId(@Param("traceId") String traceId);

    @Query(value = """
            SELECT *
            FROM clarops_challenge_schema.events
            WHERE trace_id = :traceId
            ORDER BY occurred_at DESC, id DESC
            LIMIT 1
            """, nativeQuery = true)
    Optional<Event> findLatestEvent(@Param("traceId") String traceId);
}
