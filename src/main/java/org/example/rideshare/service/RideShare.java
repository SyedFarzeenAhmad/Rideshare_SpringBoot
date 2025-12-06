package org.example.rideshare.service;

import lombok.RequiredArgsConstructor;
import org.example.rideshare.dto.CreateRideRequest;
import org.example.rideshare.exception.BadRequestException;
import org.example.rideshare.exception.NotFoundException;
import org.example.rideshare.model.Ride;
import org.example.rideshare.model.User;
import org.example.rideshare.repository.RideRepository;
import org.example.rideshare.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RideService {

    private final RideRepository rideRepo;
    private final UserRepository userRepo;

    public Ride createRide(CreateRideRequest req, String username) {
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));

        Ride ride = new Ride();
        ride.setUserId(user.getId());
        ride.setPickupLocation(req.getPickupLocation());
        ride.setDropLocation(req.getDropLocation());
        ride.setStatus("REQUESTED");
        ride.setCreatedAt(new Date());

        return rideRepo.save(ride);
    }

    public List<Ride> getMyRides(String username) {
        String userId = userRepo.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"))
                .getId();

        return rideRepo.findByUserId(userId);
    }

    public List<Ride> getPendingRides() {
        return rideRepo.findByStatus("REQUESTED");
    }

    public Ride acceptRide(String rideId, String driverUsername) {
        Ride ride = rideRepo.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));

        if (!ride.getStatus().equals("REQUESTED"))
            throw new BadRequestException("Ride already accepted");

        User driver = userRepo.findByUsername(driverUsername)
                .orElseThrow(() -> new NotFoundException("Driver not found"));

        ride.setDriverId(driver.getId());
        ride.setStatus("ACCEPTED");

        return rideRepo.save(ride);
    }

    public Ride completeRide(String rideId) {
        Ride ride = rideRepo.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));

        if (!ride.getStatus().equals("ACCEPTED"))
            throw new BadRequestException("Ride not accepted yet");

        ride.setStatus("COMPLETED");
        return rideRepo.save(ride);
    }
}
