package com.clara.challenge.features.trace;

import com.clara.challenge.models.trace.Trace;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class TraceController {

    private final TraceService traceService;

    @GetMapping("/traces/{traceId}/status")
    public ResponseEntity<Trace> getTrace(@PathVariable("traceId") String traceId) {
        return ResponseEntity.of(traceService.getTrace(traceId));
    }
}
