package com.example.policeadmin.mapreport;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

    private final MapReportService service;

    public HealthController(MapReportService service) {
        this.service = service;
    }

    /** GET /api/v1/health            -> 200 if the service is up (fast, no Firestore call)
     *  GET /api/v1/health?deep=true  -> also checks Firestore; 503 if it is unreachable */
    @GetMapping
    public ResponseEntity<Map<String, String>> health(@RequestParam(defaultValue = "false") boolean deep) {
        if (!deep) return ResponseEntity.ok(Map.of("status", "UP"));
        try {
            service.pingFirestore();
            return ResponseEntity.ok(Map.of("status", "UP", "firestore", "UP"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(503).body(Map.of("status", "DOWN", "firestore", "DOWN"));
        }
    }
}
