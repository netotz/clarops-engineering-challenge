package com.clara.challenge.features.trace;

import com.clara.challenge.models.trace.Trace;
import com.clara.challenge.models.trace.TraceStatus;
import org.springframework.stereotype.Service;

@Service
public class TraceService {

    public Trace getTrace(String traceId) {
        return new Trace(traceId, TraceStatus.STARTED);
    }
}
