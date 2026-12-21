package com.clara.challenge;

import com.clara.challenge.models.trace.Trace;
import com.clara.challenge.trace.TraceService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class TraceController {

    private static final Logger LOGGER = LoggerFactory.getLogger(TraceController.class);

    private final TraceService traceService;

    @GetMapping("/traces/{traceId}/status")
    public Trace getTrace(@PathVariable("traceId") String traceId) {
        LOGGER.info("Trace status requested for traceId={}", traceId);

        return traceService.getTrace(traceId);
    }
}
