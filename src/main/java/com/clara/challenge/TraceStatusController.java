package com.clara.challenge;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TraceStatusController {

  private static final Logger LOGGER = LoggerFactory.getLogger(TraceStatusController.class);

  @GetMapping("/traces/{traceId}/status")
  public ResponseEntity<Void> getTraceStatus(@PathVariable("traceId") String traceId) {
    LOGGER.info("Trace status requested for traceId={}", traceId);
    return ResponseEntity.ok().build();
  }
}
