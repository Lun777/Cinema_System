package com.server.service;

import com.server.DAO.CinemaRoomDAO;
import com.server.schemas.CinemaRoom;

import java.util.List;

public class CinemaRoomService implements Service<CinemaRoom> {
    private final CinemaRoomDAO cinemaRoomDAO = new CinemaRoomDAO();

    @Override
    public CinemaRoom findObjectId(int id) {
        CinemaRoom cinemaRoom = (CinemaRoom) cinemaRoomDAO.findById(id);
        return cinemaRoom;
    }

    public CinemaRoom findObjectName(String name) {
        CinemaRoom cinemaRoom = (CinemaRoom) cinemaRoomDAO.findByName(name);
        return cinemaRoom;
    }

    @Override
    public void saveObject(CinemaRoom room) {
        cinemaRoomDAO.save(room);
    }

    @Override
    public void deleteObject(CinemaRoom room) {
        cinemaRoomDAO.delete(room);
    }

    @Override
    public void updateObject(CinemaRoom room) {
        cinemaRoomDAO.update(room);
    }

    @Override
    public List<CinemaRoom> findAllObjects() {
        List<CinemaRoom> rooms = (List<CinemaRoom>) cinemaRoomDAO.findAll();
        return rooms;
    }
}
