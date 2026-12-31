package net.skillspire.fleet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

// Wed TODO 3a done. The four AWS SDK imports. RequestBody here is the SDK's class, not Spring's @RequestBody.
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

// Writes the fleet summary report to the S3 bucket as a JSON file (Week 14 Wednesday).
@Service
public class FleetReportService {
    // Given for Friday. Logs with SLF4J instead of System.out.println.
    private static final Logger log = LoggerFactory.getLogger(FleetReportService.class);

    // Given. The object key: the file's path inside the bucket. Each export replaces the file.
    static final String KEY = "reports/fleet-summary.json";

    // Wed TODO 3b done. What the service needs.
    private final VehicleService vehicles;
    private final ObjectMapper mapper;
    private final String bucket;
    private final S3Client s3;

    // Wed TODO 3c done. @Value reads a setting from application.properties (or the environment variable
    // that replaces it). The S3 client gets no keys: on EC2 the SDK finds the instance's IAM role itself.
    public FleetReportService(VehicleService vehicles, ObjectMapper mapper,
                              @Value("${fleet.report.bucket}") String bucket,
                              @Value("${fleet.report.region}") String region) {
        this.vehicles = vehicles;
        this.mapper = mapper;
        this.bucket = bucket;
        this.s3 = S3Client.builder().region(Region.of(region)).build();
    }

    // Wed TODO 3d done. False on your laptop, where fleet.report.bucket is empty.
    public boolean isConfigured() {
        return !bucket.isBlank();
    }

    // Wed TODO 3e done. Same JSON as GET /fleet/summary, written to s3://<bucket>/reports/fleet-summary.json.
    public String export() throws JsonProcessingException {
        String json = mapper.writeValueAsString(vehicles.summary());
        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucket)
                .key(KEY)
                .contentType("application/json")
                .build();
        s3.putObject(request, RequestBody.fromString(json));
        String location = "s3://" + bucket + "/" + KEY;
        log.info("Wrote {} to {}", json, location);
        return location;
    }
}
