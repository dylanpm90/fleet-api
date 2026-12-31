package net.skillspire.fleet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Given for Week 16 Monday. GET /vehicles/{id}/recalls asks the external recall service about one
// vehicle. It is a separate controller, so Week 13's @WebMvcTest(VehicleController.class) test
// does not need a RecallClient.
@RestController
@RequestMapping("/vehicles")
public class RecallController {
    private static final Logger log = LoggerFactory.getLogger(RecallController.class);

    private final VehicleService vehicles;
    private final RecallClient recalls;

    public RecallController(VehicleService vehicles, RecallClient recalls) {
        this.vehicles = vehicles;
        this.recalls = recalls;
    }

    @GetMapping("/{id}/recalls")
    public ResponseEntity<RecallStatus> getRecalls(@PathVariable("id") String id) {
        log.info("GET /vehicles/{}/recalls -> RecallController.getRecalls", id);
        if (vehicles.findById(id) == null) {
            return ResponseEntity.notFound().build();          // 404: not our vehicle, no outside call
        }
        RecallStatus status = recalls.check(id);
        if (status == null) {
            // The friendly error: 503 with a message the user can act on, instead of a 500 and a stack trace.
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(new RecallStatus(id, null, "Recall check unavailable. Try again later."));
        }
        return ResponseEntity.ok(status);                       // 200 with the service's answer
    }
}
