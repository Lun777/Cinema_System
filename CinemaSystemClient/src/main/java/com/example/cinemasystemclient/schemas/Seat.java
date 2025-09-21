package com.example.cinemasystemclient.schemas;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Seat implements Serializable {
    private int id;
    private int seatNumber;
    private char row;
    private CinemaRoom cinemaRoom;
    private List<SeatReservation> seatReservations;
    private List<Ticket> tickets;

    public Seat() {

    }

    public Seat(int id, int seatNumber, char row) {
        this.id = id;
        this.seatNumber = seatNumber;
        this.row = row;
        seatReservations = new ArrayList<>();
        tickets = new ArrayList<>();
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setSeatNumber(int seatNumber) {
        this.seatNumber = seatNumber;
    }

    public void setRow(char row) {
        this.row = row;
    }

    public void setCinemaRoom(CinemaRoom cinemaRoom) {
        this.cinemaRoom = cinemaRoom;
    }

    public void setSeatReservations(List<SeatReservation> seatReservations) {
        this.seatReservations = seatReservations;
    }

    public void addSeatReservation(SeatReservation seatReservation) {
        seatReservation.setSeat(this);
        seatReservations.add(seatReservation);
    }

    public void setTickets(List<Ticket> tickets) {
        this.tickets = tickets;
    }

    public void addTicket(Ticket ticket) {
        ticket.setSeat(this);
        tickets.add(ticket);
    }

    public int getId() {
        return id;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public char getRow() {
        return row;
    }

    public CinemaRoom getCinemaRoom() {
        return cinemaRoom;
    }

    public List<SeatReservation> getSeatReservations() {
        return seatReservations;
    }

    public List<Ticket> getTickets() {
        return tickets;
    }
}
