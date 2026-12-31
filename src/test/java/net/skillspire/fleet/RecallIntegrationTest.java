package net.skillspire.fleet;

import java.net.SocketTimeoutException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.client.AutoConfigureMockRestServiceServer;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Given: the imports, the annotations, RECALL_URL and the two fields.
// The whole app runs, as in FleetIntegrationTest, except the external recall service.
// @AutoConfigureMockRestServiceServer makes RecallClient's RestClient send its requests to a mock server
// in the test. recallServer.expect(...) says which request to expect; andRespond(...) says what to answer.
// No request leaves your computer.
@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureMockRestServiceServer
@ActiveProfiles("test")
class RecallIntegrationTest {

    // recall.base-url in application-test.properties, plus RecallClient's path.
    private static final String RECALL_URL = "http://recalls.test/recalls/T-301";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MockRestServiceServer recallServer;

    // Mon TODO 5a done. Success: the mock answers 200 with JSON; the Fleet API passes it on.
    @Test
    void recallServiceSuccessReturns200() throws Exception {
        recallServer.expect(requestTo(RECALL_URL))
                .andRespond(withSuccess("{\"vehicleId\":\"T-301\",\"openRecalls\":1,\"message\":\"Brake light wiring\"}",
                        MediaType.APPLICATION_JSON));

        mockMvc.perform(get("/vehicles/T-301/recalls"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openRecalls").value(1))
                .andExpect(jsonPath("$.message").value("Brake light wiring"));

        recallServer.verify();   // the expected request was really sent
    }

    // Mon TODO 5b done. Failure: the mock answers 500. Before Mon TODO 6 this test failed with an
    // exception (HttpServerErrorException); now the app answers a friendly 503.
    @Test
    void recallService500ReturnsFriendly503() throws Exception {
        recallServer.expect(requestTo(RECALL_URL))
                .andRespond(withServerError());

        mockMvc.perform(get("/vehicles/T-301/recalls"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("Recall check unavailable. Try again later."));
    }

    // Mon TODO 5c done (cut if behind: lab). Failure: the call times out. withException throws a
    // timeout exception at once, so the test does not wait 2 seconds.
    @Test
    void recallServiceTimeoutReturnsFriendly503() throws Exception {
        recallServer.expect(requestTo(RECALL_URL))
                .andRespond(withException(new SocketTimeoutException("Read timed out")));

        mockMvc.perform(get("/vehicles/T-301/recalls"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("Recall check unavailable. Try again later."));
    }
}
