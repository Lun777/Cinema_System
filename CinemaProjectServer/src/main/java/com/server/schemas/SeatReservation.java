package com.server.schemas;

import com.google.gson.annotations.Expose;
import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "seat_reservation")
public class SeatReservation implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;
    @Column(name = "end_reservation")
    private LocalDateTime endReservation;
    @Expose(serialize = false)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "seance_id")
    private Seance seance;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "seat_id")
    private Seat seat;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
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

    @Override
    public String toString() {
        return "SeatReservation{" +
                "id=" + id +
                ", endReservation=" + endReservation +
                ", seat=" + seat +
                ", user=" + user +
                '}';
    }
}
