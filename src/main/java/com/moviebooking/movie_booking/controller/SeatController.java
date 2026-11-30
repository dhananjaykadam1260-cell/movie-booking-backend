package com.moviebooking.movie_booking.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.moviebooking.movie_booking.dto.SeatLockRequest;
import com.moviebooking.movie_booking.model.Seat;
import com.moviebooking.movie_booking.service.SeatService;

@RestController
@RequestMapping("/api/seats")
@CrossOrigin(origins = "http://localhost:5173")
public class SeatController {

    private final SeatService seatService;

    public SeatController(SeatService seatService) {
        this.seatService = seatService;
    }

    @PostMapping
    public Seat addSeat(
            @RequestParam Long showId,
            @RequestBody Seat seat) {
        return seatService.addSeat(showId, seat);
    }

    @GetMapping("/show/{showId}")
    public List<Seat> getSeats(@PathVariable Long showId) {
        return seatService.getSeatsByShow(showId);
    }

    @PostMapping("/lock")
    public ResponseEntity<?> lockSeat(
            @RequestBody SeatLockRequest request,
            Authentication authentication) {

        boolean locked = seatService.lockSeat(
                request.getShowId(),
                request.getSeatId(),
                authentication.getName()
        );

        if (!locked) {
            return ResponseEntity.status(409)
                    .body(Map.of("message", "Seat is already locked"));
        }

        return ResponseEntity.ok(
                Map.of("message", "Seat locked for 5 minutes")
        );
    }

    @DeleteMapping("/unlock")
    public ResponseEntity<?> unlockSeat(
            @RequestBody SeatLockRequest request,
            Authentication authentication) {

        boolean unlocked = seatService.unlockSeat(
                request.getShowId(),
                request.getSeatId(),
                authentication.getName()
        );

        if (!unlocked) {
            return ResponseEntity.status(409)
                    .body(Map.of("message", "You do not own this seat lock"));
        }

        return ResponseEntity.ok(
                Map.of("message", "Seat unlocked successfully")
        );
    }
}