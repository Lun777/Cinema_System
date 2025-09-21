package com.example.cinemasystemclient.schemas;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Ticket implements Serializable {
    private int id;
    private LocalDateTime purchaseTime;
    private Seance seance;
    private Seat seat;
    private User user;

    public Ticket() {

    }

    public Ticket(int id) {
        this.id = id;
        this.purchaseTime = LocalDateTime.now();
    }

    public Ticket(int id, LocalDateTime purchaseTime) {
        this.id = id;
        this.purchaseTime = purchaseTime;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setPurchaseTime(LocalDateTime purchaseTime) {
        this.purchaseTime = purchaseTime;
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

    public LocalDateTime getPurchaseTime() {
        return purchaseTime;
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
