package net.skillspire.fleet;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Week 16 Monday. Integration tests: the whole app runs (controllers, VehicleService, the repository,
// the H2 database and FleetSeeder's four vehicles). Nothing is mocked here.
// Mon TODO 1a done. @SpringBootTest loads the whole application context. @AutoConfigureMockMvc adds
// a MockMvc that sends simulated HTTP requests into it, with no server running.
// Mon TODO 2b done. @ActiveProfiles("test") also loads application-test.properties (the fleet_test
// database). @Transactional rolls back what each test writes, so every test starts with the same 4 vehicles.
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class FleetIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    // Mon TODO 1b done. A known ID: 200 and the Volvo row that FleetSeeder saved. No when(...) this time:
    // the data comes from the real service and database.
    @Test
    void knownIdReturns200FromDatabase() throws Exception {
        mockMvc.perform(get("/vehicles/T-301"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.brand").value("Volvo"))
                .andExpect(jsonPath("$.dailyRate").value(200));
    }

    // Mon TODO 1c done. An unknown ID: the real service finds no row, the controller answers 404.
    @Test
    void unknownIdReturns404() throws Exception {
        mockMvc.perform(get("/vehicles/X-999"))
                .andExpect(status().isNotFound());
    }

    // Mon TODO 1d done. A second controller and the whole fleet: 4 vehicles, 60 + 200 + 75 + 25 = 360.
    @Test
    void summaryCountsFourVehicles() throws Exception {
        mockMvc.perform(get("/fleet/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehicleCount").value(4))
                .andExpect(jsonPath("$.totalDailyRate").value(360));
    }

    // Mon TODO 2c done. POST saves a fifth vehicle; the summary in the same test sees 5.
    // @Transactional rolls the row back afterwards, so summaryCountsFourVehicles still sees 4.
    @Test
    void addedVehicleIsCountedThenRolledBack() throws Exception {
        mockMvc.perform(post("/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"E-402\",\"type\":\"ElectricCar\",\"brand\":\"Kia\",\"year\":2024,\"dailyRate\":75}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("E-402"));

        mockMvc.perform(get("/fleet/summary"))
                .andExpect(jsonPath("$.vehicleCount").value(5));
    }

    // Mon TODO 3 done. Invalid input: no id. Written before Mon TODO 4, it failed with an exception
    // (JpaSystemException). After the check in VehicleController it passes with 400.
    @Test
    void postWithoutIdReturns400() throws Exception {
        mockMvc.perform(post("/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"Car\",\"brand\":\"Kia\",\"year\":2024,\"dailyRate\":55}"))
                .andExpect(status().isBadRequest());
    }
}
