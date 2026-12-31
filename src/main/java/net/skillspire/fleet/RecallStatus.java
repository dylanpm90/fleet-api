package net.skillspire.fleet;

// Given for Week 16 Monday. What the recall service sends, and what GET /vehicles/{id}/recalls answers:
// {"vehicleId":"T-301","openRecalls":1,"message":"Brake light wiring"}
// A record is a short way to write a class with final fields, a constructor and a getter for
// each field (vehicleId(), openRecalls(), message()). Jackson reads and writes it like VehicleSummary.
// openRecalls is an Integer, not an int, so it can be null when the recall check failed.
public record RecallStatus(String vehicleId, Integer openRecalls, String message) {
}
