package net.skillspire.fleet;

import java.util.List;

// Fri TODO 3a done. SLF4J is the logging API; Spring Boot ships it with Logback behind it.
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// The controller handles HTTP only and HAS A VehicleService.
@RestController
@RequestMapping("/vehicles")
public class VehicleController {
    // Fri TODO 3b done. One logger per class, named after the class. static: one for all objects.
    private static final Logger log = LoggerFactory.getLogger(VehicleController.class);

    private final VehicleService service;

    public VehicleController(VehicleService service) {
        this.service = service;
        // Fri TODO 3c done. Each System.out.println is now log.info.
        log.info("VehicleController created; Spring passed in the VehicleService");
    }

    // TODO 1 done. ResponseEntity lets the method choose the status code as well as the body.
    @GetMapping("/{id}")
    public ResponseEntity<VehicleSummary> getVehicle(@PathVariable("id") String id) {
        // {} is a placeholder: SLF4J puts id there.
        log.info("GET /vehicles/{} -> VehicleController.getVehicle", id);
        VehicleSummary found = service.findById(id);
        if (found == null) {
            // Fri TODO 3d done. WARN: not a crash, but worth finding in the log later.
            log.warn("Vehicle {} not found, answering 404", id);
            return ResponseEntity.notFound().build();   // 404, no body
        }
        return ResponseEntity.ok(found);                // 200 with the JSON
    }

    // TODO 2b done. GET /vehicles returns every vehicle as a JSON list.
    // TODO 5c done (if ahead). ?brand=Volvo keeps only that brand. With no brand, all four.
    @GetMapping
    public List<VehicleSummary> getVehicles(@RequestParam(name = "brand", required = false) String brand) {
        log.info("GET /vehicles -> VehicleController.getVehicles");
        if (brand == null) {
            return service.findAll();
        }
        return service.findByBrand(brand);
    }

    // Week 13 Wednesday's optional lab, plus one check (Week 16 Monday).
    @PostMapping
    public ResponseEntity<VehicleSummary> addVehicle(@RequestBody VehicleEntity vehicle) {
        log.info("POST /vehicles -> VehicleController.addVehicle");
        // Mon TODO 4 done. The ID is required: without it the database cannot save the row and the
        // request ended in an unhandled exception. Answer 400 Bad Request before calling the service.
        if (vehicle.getId() == null || vehicle.getId().isBlank()) {
            log.warn("POST /vehicles without an id, answering 400");
            return ResponseEntity.badRequest().build();         // 400, no body
        }
        VehicleSummary saved = service.add(vehicle);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);   // 201
    }
}
