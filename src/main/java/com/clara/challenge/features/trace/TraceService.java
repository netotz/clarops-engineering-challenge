package com.clara.challenge.features.trace;

import com.clara.challenge.models.trace.Trace;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TraceService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TraceService.class);

    private final TraceRepository traceRepository;

    @Transactional(readOnly = true)
    public Optional<Trace> getTrace(String traceId) {
        var result = traceRepository
                .findByTraceId(traceId);

        if (result.isEmpty()) {
            LOGGER.info("Trace not found for traceId={}", traceId);

            return result;
        }

        var trace = result.get();
        trace
                .setEventsReceived(traceRepository
                        .countEventsByTraceId(traceId));

        traceRepository
                .findLatestEvent(traceId)
                .ifPresent(event -> trace
                        .describeLastEvent(
                                event.getEventName(),
                                event.getResult().name()));

        LOGGER.info("Read trace status for traceId={} status={}", traceId, trace.getStatus());

        return result;
    }
}
