package net.skillspire.fleet;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// From Wednesday. Spring Boot calls run() once, right after the app starts. It builds the four
// Week 12 Part C vehicles and saves each one as a flat row, so the Week 12 classes still work
// out each daily rate. H2 starts empty on every run, so this runs every time.
@Component
public class FleetSeeder implements CommandLineRunner {
    // Given for Friday. Logs with SLF4J instead of System.out.println. Same message as before.
    private static final Logger log = LoggerFactory.getLogger(FleetSeeder.class);

    private final VehicleRepository repository;

    public FleetSeeder(VehicleRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        List<Vehicle> week12 = List.of(
                new Car("C-201", "Toyota", 2022, 5),
                new Truck("T-301", "Volvo", 2020, 12),
                new ElectricCar("E-401", "Tesla", 2024, 5, 500),
                new ElectricScooter("S-501", "Segway", 2023));
        for (Vehicle v : week12) {
            String type = v.getClass().getSimpleName();
            repository.save(new VehicleEntity(v.getId(), type, v.getBrand(), v.getYear(), v.dailyRate()));
        }
        log.info("FleetSeeder: saved {} vehicles to H2", repository.count());
    }
}
