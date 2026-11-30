package com.moviebooking.movie_booking.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.moviebooking.movie_booking.model.Seat;
import com.moviebooking.movie_booking.model.Show;
import com.moviebooking.movie_booking.repository.SeatRepository;
import com.moviebooking.movie_booking.repository.ShowRepository;

@Service
public class SeatService {

    private final SeatRepository seatRepository;
    private final ShowRepository showRepository;
    private final SeatLockService seatLockService;

    public SeatService(
            SeatRepository seatRepository,
            ShowRepository showRepository,
            SeatLockService seatLockService) {

        this.seatRepository = seatRepository;
        this.showRepository = showRepository;
        this.seatLockService = seatLockService;
    }

    public Seat addSeat(Long showId, Seat seat) {

        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new RuntimeException("Show not found"));

        seat.setShow(show);
        return seatRepository.save(seat);
    }

    public List<Seat> getSeatsByShow(Long showId) {
        return seatRepository.findByShowId(showId);
    }

    public boolean lockSeat(
            Long showId,
            Long seatId,
            String userEmail) {

        Seat seat = seatRepository.findById(seatId)
                .orElseThrow(() -> new RuntimeException("Seat not found"));

        if (!seat.getShow().getId().equals(showId)) {
            throw new RuntimeException("Seat does not belong to this show");
        }

        if (seat.isBooked()) {
            throw new RuntimeException("Seat is already booked");
        }

        return seatLockService.lockSeat(showId, seatId, userEmail);
    }

    public boolean unlockSeat(
            Long showId,
            Long seatId,
            String userEmail) {

        return seatLockService.unlockSeat(showId, seatId, userEmail);
    }
}