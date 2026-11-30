package com.moviebooking.movie_booking.dto;

public class SeatLockRequest {

    private Long showId;
    private Long seatId;

    public Long getShowId() {
        return showId;
    }

    public void setShowId(Long showId) {
        this.showId = showId;
    }

    public Long getSeatId() {
        return seatId;
    }

    public void setSeatId(Long seatId) {
        this.seatId = seatId;
    }
}