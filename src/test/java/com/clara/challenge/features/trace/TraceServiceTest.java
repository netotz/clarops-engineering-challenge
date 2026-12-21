package com.clara.challenge.features.trace;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.clara.challenge.models.trace.Trace;
import com.clara.challenge.models.trace.TraceStatus;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.util.ReflectionTestUtils;

class TraceServiceTest {

    private static final String TRACE_ID = "test-trace";
    private static final Instant NOW = Instant.parse("2026-06-15T10:00:30Z");

    private final TraceRepository repository = mock(TraceRepository.class);
    private final TraceService service = new TraceService(repository, Clock.fixed(NOW, ZoneOffset.UTC));

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = "APPROVED")
    void getTrace_WhenDeadlineEqualsNow_ReturnsExpiredStatus(String nextEventName) {
        var trace = new Trace(TRACE_ID, TraceStatus.STARTED);
        trace.updateExpectation(nextEventName, NOW);
        var expired = new Trace(TRACE_ID, TraceStatus.TTL_EXPIRED_FOR_EVENT);
        when(repository.findByTraceId(TRACE_ID)).thenReturn(Optional.of(trace), Optional.of(expired));
        when(repository.expireIfCurrent(trace.getId(), trace.getVersion(), trace.getStatus(),
                TraceStatus.TTL_EXPIRED_FOR_EVENT, NOW)).thenReturn(1);

        var result = service.getTrace(TRACE_ID)
                .orElseThrow();

        assertEquals(TraceStatus.TTL_EXPIRED_FOR_EVENT, result.getStatus());
    }

    @ParameterizedTest
    @CsvSource({
        "STARTED,",
        "WAITING_OTHER_EVENT, 2026-06-15T10:00:31Z",
        "COMPLETED, 2026-06-15T10:00:29Z",
        "TTL_EXPIRED_FOR_EVENT, 2026-06-15T10:00:29Z"
    })
    void getTrace_WhenExpiryDoesNotApply_ReturnsStoredStatus(TraceStatus status, Instant deadline) {
        var trace = new Trace(TRACE_ID, status);
        ReflectionTestUtils.setField(trace, "nextExpectedBefore", deadline);
        when(repository.findByTraceId(TRACE_ID)).thenReturn(Optional.of(trace), Optional.empty());

        var result = service.getTrace(TRACE_ID)
                .orElseThrow();

        assertEquals(status, result.getStatus());
    }

    @Test
    void getTrace_WhenConcurrentUpdateWins_ReturnsNewDeadline() {
        var previous = new Trace(TRACE_ID, TraceStatus.STARTED);
        previous.updateExpectation("APPROVED", NOW.minusSeconds(1));
        var current = new Trace(TRACE_ID, TraceStatus.STARTED);
        var newDeadline = NOW.plusSeconds(30);
        current.updateExpectation("CONFIRMED", newDeadline);
        when(repository.findByTraceId(TRACE_ID)).thenReturn(Optional.of(previous), Optional.of(current));

        var result = service.getTrace(TRACE_ID)
                .orElseThrow();

        assertEquals(newDeadline, result.getNextExpectedBefore());
        verify(repository).expireIfCurrent(previous.getId(), previous.getVersion(),
                TraceStatus.WAITING_OTHER_EVENT, TraceStatus.TTL_EXPIRED_FOR_EVENT, NOW);
    }
}
