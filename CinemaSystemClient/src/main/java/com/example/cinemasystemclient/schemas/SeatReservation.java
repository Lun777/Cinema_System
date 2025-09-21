package com.example.cinemasystemclient.schemas;

import java.io.Serializable;
import java.time.LocalDateTime;

public class SeatReservation implements Serializable {
    private int id;
    private LocalDateTime endReservation;
    private Seance seance;
    private Seat seat;
    private User user;

    public SeatReservation() {

    }

    public SeatReservation(int id) {
        this.id = id;
        this.endReservation = LocalDateTime.now().plusMinutes(30);
    }

    public SeatReservation(int id, LocalDateTime endReservation) {
        this.id = id;
        this.endReservation = endReservation;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setEndReservation(LocalDateTime endReservation) {
        this.endReservation = endReservation;
    }

    public void setSeance(Seance seance) {
        this.seance = seance;
    }

    public void setSeat(Seat seat) {
        this.seat = seat;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public int getId() {
        return id;
    }

    public LocalDateTime getEndReservation() {
        return endReservation;
    }

    public Seance getSeance() {
        return seance;
    }

    public Seat getSeat() {
        return seat;
    }

    public User getUser() {
        return user;
    }
}
