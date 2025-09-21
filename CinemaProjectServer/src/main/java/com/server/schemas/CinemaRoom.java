package com.server.schemas;

import com.google.gson.annotations.Expose;
import jakarta.persistence.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cinema_room")
public class CinemaRoom implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;
    @Column(name = "cinema_room_name")
    private String cinemaRoomName;
    @Column(name = "total_seats")
    private int totalSeats;
    @OneToMany(mappedBy = "cinemaRoom", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Seat> seats;
    @Expose(serialize = false)
    @OneToMany(mappedBy = "cinemaRoom", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Seance> seances;

    public CinemaRoom() {

    }

    public CinemaRoom(int id, String cinemaRoomName, int totalSeats) {
        this.id = id;
        this.cinemaRoomName = cinemaRoomName;
        this.totalSeats = totalSeats;
        seats = new ArrayList<>();
        seances = new ArrayList<>();
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setCinemaRoomName(String cinemaRoomName) {
        this.cinemaRoomName = cinemaRoomName;
    }

    public void setTotalSeats(int totalSeats) {
        this.totalSeats = totalSeats;
    }

    public void setSeats(List<Seat> seats) {
        this.seats = seats;
    }

    public void addSeat(Seat seat) {
        seat.setCinemaRoom(this);
        seats.add(seat);
    }

    public void setSeances(List<Seance> sessions) {
        this.seances = sessions;
    }

    public void addSeance(Seance seance) {
        seance.setCinemaRoom(this);
        seances.add(seance);
    }

    public int getId() {
        return id;
    }

    public String getCinemaRoomName() {
        return cinemaRoomName;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public List<Seat> getSeats() {
        return seats;
    }

    public List<Seance> getSeances() {
        return seances;
    }

    @Override
    public String toString() {
        return "CinemaRoom{" +
                "id=" + id +
                ", cinemaRoomName='" + cinemaRoomName + '\'' +
                ", totalSeats=" + totalSeats +
                ", seats=" + seats +
                '}';
    }
}
