
package com.example.policeadmin.mapreport;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/map-reports")
public class MapReportController {

    private static final Logger logger =
            LoggerFactory.getLogger(MapReportController.class);

    private final MapReportService service;

    public MapReportController(MapReportService service) {
        this.service = service;
    }

    // GET ALL MAP REPORTS
    @GetMapping
    public List<MapReport> list() {

        logger.info("GET /api/v1/map-reports - Request received");

        try {
            List<MapReport> reports = service.list();

            logger.info(
                    "GET completed successfully. Total reports: {} | Status: 200 OK",
                    reports.size()
            );

            return reports;

        } catch (Exception e) {
            logger.error("Failed to retrieve map reports", e);
            throw e;
        }
    }

    // CREATE MAP REPORT
    @PostMapping
    public ResponseEntity<MapReport> create(
            @Valid @RequestBody MapReportRequest body,
            @RequestHeader(value = "Idempotency-Key", required = false)
            String key) {

        logger.info("POST /api/v1/map-reports - Create request received");

        try {
            var result = service.create(body, key);

            HttpStatus status = result.created()
                    ? HttpStatus.CREATED
                    : HttpStatus.OK;

            if (result.created()) {
                logger.info(
                        "Map report created successfully. ID: {} | Status: 201 CREATED",
                        result.report().id()
                );
            } else {
                logger.info(
                        "Existing map report returned (Idempotency replay). ID: {} | Status: 200 OK",
                        result.report().id()
                );
            }

            return ResponseEntity.status(status)
                    .location(URI.create(
                            "/api/v1/map-reports/" + result.report().id()
                    ))
                    .body(result.report());

        } catch (Exception e) {
            logger.error("Failed to create map report", e);
            throw e;
        }
    }

    // UPDATE MAP REPORT
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(
            @PathVariable String id,
            @Valid @RequestBody MapReportRequest body) {

        logger.info("PUT /api/v1/map-reports/{} - Update request received", id);

        try {
            service.update(id, body);

            logger.info(
                    "Map report updated successfully. ID: {} | Status: 204 NO CONTENT",
                    id
            );

        } catch (Exception e) {
            logger.error("Failed to update map report. ID: {}", id, e);
            throw e;
        }
    }

    // DELETE MAP REPORT
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {

        logger.info("DELETE /api/v1/map-reports/{} - Delete request received", id);

        try {
            service.delete(id);

            logger.info(
                    "Map report deleted successfully. ID: {} | Status: 204 NO CONTENT",
                    id
            );

        } catch (Exception e) {
            logger.error("Failed to delete map report. ID: {}", id, e);
            throw e;
        }
    }
}
