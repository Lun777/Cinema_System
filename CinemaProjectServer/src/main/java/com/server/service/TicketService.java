package com.server.service;

import com.server.DAO.TicketDAO;
import com.server.schemas.Ticket;

import java.util.List;

public class TicketService implements Service<Ticket> {
    private final TicketDAO ticketDAO = new TicketDAO();

    @Override
    public Ticket findObjectId(int id) {
        Ticket ticket = (Ticket) ticketDAO.findById(id);
        return ticket;
    }

    public Ticket findObjectSeanceSeatId(int seanceId, int seatId) {
        Ticket ticket = (Ticket) ticketDAO.findBySeanceAndSeatId(seanceId, seatId);
        return ticket;
    }

    @Override
    public void saveObject(Ticket ticket) {
        ticketDAO.save(ticket);
    }

    @Override
    public void deleteObject(Ticket ticket) {
        ticketDAO.delete(ticket);
    }

    @Override
    public void updateObject(Ticket ticket) {
        ticketDAO.update(ticket);
    }

    @Override
    public List<Ticket> findAllObjects() {
        List<Ticket> tickets = (List<Ticket>) ticketDAO.findAll();
        return tickets;
    }

    public List<Ticket> findAllObjectsSeanceUserId(int seanceId, int userId) {
        List<Ticket> tickets = (List<Ticket>) ticketDAO.findBySeanceAndUserId(seanceId, userId);
        return tickets;
    }
}
