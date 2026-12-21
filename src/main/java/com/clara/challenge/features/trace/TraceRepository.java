package com.clara.challenge.features.trace;

import com.clara.challenge.models.trace.Trace;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TraceRepository extends JpaRepository<Trace, Long> {

    Optional<Trace> findByTraceId(String traceId);

    @Query("select count(e) from Event e where e.traceId = :traceId")
    long countEventsByTraceId(@Param("traceId") String traceId);
}
