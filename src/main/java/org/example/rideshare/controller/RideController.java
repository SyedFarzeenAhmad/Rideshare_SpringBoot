package org.example.rideshare.controller;

import lombok.RequiredArgsConstructor;
import org.example.rideshare.dto.CreateRideRequest;
import org.example.rideshare.service.RideService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class RideController {

    private final RideService rideService;

    @PostMapping("/rides")
    public ResponseEntity<?> createRide(@RequestBody CreateRideRequest req, Principal principal) {
        return ResponseEntity.ok(rideService.createRide(req, principal.getName()));
    }

    @GetMapping("/user/rides")
    public ResponseEntity<?> myRides(Principal principal) {
        return ResponseEntity.ok(rideService.getMyRides(principal.getName()));
    }

    @GetMapping("/driver/rides/requests")
    public ResponseEntity<?> requests() {
        return ResponseEntity.ok(rideService.getPendingRides());
    }

    @PostMapping("/driver/rides/{id}/accept")
    public ResponseEntity<?> accept(@PathVariable String id, Principal principal) {
        return ResponseEntity.ok(rideService.acceptRide(id, principal.getName()));
    }

    @PostMapping("/rides/{id}/complete")
    public ResponseEntity<?> complete(@PathVariable String id) {
        return ResponseEntity.ok(rideService.completeRide(id));
    }
}
