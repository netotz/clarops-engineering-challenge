package com.clara.challenge.features.trace;

import com.clara.challenge.models.trace.Trace;
import com.clara.challenge.models.trace.TraceStatus;
import java.time.Clock;
import java.time.Instant;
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
    private final Clock clock;

    @Transactional
    public Optional<Trace> getTrace(String traceId) {
        var result = expireIfDue(traceId, clock.instant());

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

    private Optional<Trace> expireIfDue(String traceId, Instant now) {
        var result = traceRepository.findByTraceId(traceId);

        while (result.isPresent()) {
            var trace = result.get();

            if (!isExpiryDue(trace, now)) {
                return result;
            }

            var updatedRows = traceRepository.expireIfCurrent(
                    trace.getId(),
                    trace.getVersion(),
                    trace.getStatus(),
                    TraceStatus.TTL_EXPIRED_FOR_EVENT,
                    now);

            if (updatedRows == 1) {
                LOGGER.info("Trace expired for traceId={} previousStatus={} deadline={}",
                        traceId, trace.getStatus(), trace.getNextExpectedBefore());
            }

            // refresh after a bulk update or a concurrent change
            result = traceRepository.findByTraceId(traceId);
        }

        return result;
    }

    private boolean isExpiryDue(Trace trace, Instant now) {
        var status = trace.getStatus();
        var deadline = trace.getNextExpectedBefore();

        return (status == TraceStatus.STARTED || status == TraceStatus.WAITING_OTHER_EVENT)
                && deadline != null && !now.isBefore(deadline);
    }
}
