package com.server.service;

import com.server.DAO.DAO;
import com.server.DAO.SeatDAO;
import com.server.schemas.Seat;

import java.util.List;

public class SeatService implements Service<Seat> {
    private final DAO seatDAO = new SeatDAO();

    @Override
    public Seat findObjectId(int id) {
        Seat seat = (Seat) seatDAO.findById(id);
        return seat;
    }

    @Override
    public void saveObject(Seat seat) {
        seatDAO.save(seat);
    }

    @Override
    public void deleteObject(Seat seat) {
        seatDAO.delete(seat);
    }

    @Override
    public void updateObject(Seat seat) {
        seatDAO.update(seat);
    }

    @Override
    public List<Seat> findAllObjects() {
        List<Seat> seats = (List<Seat>) seatDAO.findAll();
        return seats;
    }
}
