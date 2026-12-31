package net.skillspire.fleet;

// Fri TODO 4a done.
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.JsonProcessingException;

// TODO 3b done. A second controller in the same package. Component scanning finds it, as on Monday,
// and Spring passes in the same VehicleService object the VehicleController gets.
// @RequestMapping("/fleet") is the start of every URL in this controller, as "/vehicles" is in VehicleController.
@RestController
@RequestMapping("/fleet")
public class FleetController {
    // Fri TODO 4b done.
    private static final Logger log = LoggerFactory.getLogger(FleetController.class);

    private final VehicleService service;
    private final FleetReportService reports;

    // Wed TODO 4a done. Spring also passes in the FleetReportService.
    public FleetController(VehicleService service, FleetReportService reports) {
        this.service = service;
        this.reports = reports;
    }

    @GetMapping("/summary")
    public FleetSummary getSummary() {
        // Fri TODO 4c done. Both System.out.println lines are now log.info.
        log.info("GET /fleet/summary -> FleetController.getSummary");
        return service.summary();
    }

    // Wed TODO 4b done. POST, not GET, because this request changes something:
    // it writes an object to S3. 503 when no bucket is set (your laptop); 200 with the location on EC2.
    @PostMapping("/export")
    public ResponseEntity<String> exportSummary() throws JsonProcessingException {
        log.info("POST /fleet/export -> FleetController.exportSummary");
        if (!reports.isConfigured()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("No report bucket set. On EC2 the service sets FLEET_REPORT_BUCKET.");
        }
        String location = reports.export();
        return ResponseEntity.ok("Saved " + location);
    }
}
