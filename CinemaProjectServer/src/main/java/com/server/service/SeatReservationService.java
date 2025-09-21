package com.server.service;

import com.server.DAO.SeatReservationDAO;
import com.server.schemas.SeatReservation;

import java.util.List;

public class SeatReservationService implements Service<SeatReservation> {
    private final SeatReservationDAO reservationDAO = new SeatReservationDAO();

    @Override
    public SeatReservation findObjectId(int id) {
        SeatReservation reservation = (SeatReservation) reservationDAO.findById(id);
        return reservation;
    }

    public SeatReservation findObjectSeanceSeatId(int seanceId, int seatId) {
        SeatReservation seatReservation = (SeatReservation) reservationDAO.findBySeanceAndSeatId(seanceId, seatId);
        return seatReservation;
    }

    public List<SeatReservation> findAllObjectsSeanceUserId(int seanceId, int userId) {
        List<SeatReservation> reservations = (List<SeatReservation>) reservationDAO.findBySeanceAndUserId(seanceId, userId);
        return reservations;
    }

    @Override
    public void saveObject(SeatReservation reservation) {
        reservationDAO.save(reservation);
    }

    @Override
    public void deleteObject(SeatReservation reservation) {
        reservationDAO.delete(reservation);
    }

    @Override
    public void updateObject(SeatReservation reservation) {
        reservationDAO.update(reservation);
    }

    @Override
    public List<SeatReservation> findAllObjects() {
        List<SeatReservation> reservations = (List<SeatReservation>) reservationDAO.findAll();
        return reservations;
    }
}
