package net.skillspire.fleet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

// Given for Week 16 Monday, except Mon TODO 6.
// Calls the external recall service over HTTP:
// GET <recall.base-url>/recalls/T-301
// RestClient is Spring's HTTP client: the app is now the one sending a request, as curl.exe does.
@Component
public class RecallClient {
    private static final Logger log = LoggerFactory.getLogger(RecallClient.class);

    private final RestClient restClient;

    // Spring Boot passes in a RestClient.Builder it has prepared. In a test with
    // @AutoConfigureMockRestServiceServer, that builder sends every request to the mock server instead.
    public RecallClient(RestClient.Builder builder, @Value("${recall.base-url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    // Returns the service's answer, or null when the call fails, as VehicleService.findById returns
    // null when there is no row. RecallController turns null into a friendly 503.
    public RecallStatus check(String vehicleId) {
        // Mon TODO 6 done. A 500 from the service, a timeout or a refused connection all throw a
        // RestClientException. Catch it, log it, and return null instead of letting the app crash.
        try {
            return restClient.get()
                    .uri("/recalls/{id}", vehicleId)
                    .retrieve()
                    .body(RecallStatus.class);
        } catch (RestClientException e) {
            log.warn("Recall service failed for {}: {}", vehicleId, e.getMessage());
            return null;
        }
    }
}
