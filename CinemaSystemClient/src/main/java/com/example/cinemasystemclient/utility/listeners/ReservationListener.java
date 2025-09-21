package com.example.cinemasystemclient.utility.listeners;

import com.example.cinemasystemclient.schemas.SeatReservation;
import com.example.cinemasystemclient.schemas.Ticket;

import java.util.List;

public interface ReservationListener {
    void onReservationUpdated(SeatReservation newReservation);
    void onReservationDeleted(SeatReservation reservation);
    void onTicketPaided(List<Ticket> tickets);
}