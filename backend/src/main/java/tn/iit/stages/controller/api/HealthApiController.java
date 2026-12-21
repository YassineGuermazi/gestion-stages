package tn.iit.stages.controller.api;

import java.time.Instant;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Technical health check endpoint used to verify backend availability
 * (and initial Angular CSR HTTP client connectivity in Issue #8).
 */
@RestController
@RequestMapping("/api/health")
public class HealthApiController {

    @GetMapping
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "application", "gestion-stages",
                "timestamp", Instant.now().toString()
        ));
    }
}
