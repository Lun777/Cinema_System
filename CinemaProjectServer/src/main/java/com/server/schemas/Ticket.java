package com.server.schemas;

import com.google.gson.annotations.Expose;
import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "ticket")
public class Ticket implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;
    @Column(name = "purchase_time")
    private LocalDateTime purchaseTime;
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

    @Override
    public String toString() {
        return "Ticket{" +
                "id=" + id +
                ", purchaseTime=" + purchaseTime +
                ", seat=" + seat +
                ", user=" + user +
                '}';
    }
}
