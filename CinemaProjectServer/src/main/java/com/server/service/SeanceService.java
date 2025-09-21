package com.server.service;

import com.server.DAO.SeanceDAO;
import com.server.schemas.Seance;

import java.util.List;

public class SeanceService implements Service<Seance> {
    private final SeanceDAO seanceDAO = new SeanceDAO();

    @Override
    public Seance findObjectId(int id) {
        Seance seance = (Seance) seanceDAO.findById(id);
        return seance;
    }

    public boolean isTimeIsBusy(Seance seance) {
        return seanceDAO.checkTimeIsBusy(seance);
    }

    @Override
    public void saveObject(Seance seance) {
        seanceDAO.save(seance);
    }

    @Override
    public void deleteObject(Seance seance) {
        seanceDAO.delete(seance);
    }

    @Override
    public void updateObject(Seance seance) {
        seanceDAO.update(seance);
    }

    @Override
    public List<Seance> findAllObjects() {
        List<Seance> seances = (List<Seance>) seanceDAO.findAll();
        return seances;
    }
}
