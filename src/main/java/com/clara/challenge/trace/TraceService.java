package com.clara.challenge.trace;

import org.springframework.stereotype.Service;

@Service
public class TraceService {

    public Trace getTrace(String traceId) {
        return new Trace(traceId, TraceStatus.STARTED, null, null, null, null, 0);
    }
}
