package com.server.service;

import com.server.DAO.DAO;
import com.server.DAO.PosterDAO;
import com.server.schemas.Poster;

import java.util.List;

public class PosterService implements Service<Poster> {
    private final DAO posterDAO = new PosterDAO();

    @Override
    public Poster findObjectId(int id) {
        Poster poster = (Poster) posterDAO.findById(id);
        return poster;
    }

    @Override
    public void saveObject(Poster poster) {
        posterDAO.save(poster);
    }

    @Override
    public void deleteObject(Poster poster) {
        posterDAO.delete(poster);
    }

    @Override
    public void updateObject(Poster poster) {
        posterDAO.update(poster);
    }

    @Override
    public List<Poster> findAllObjects() {
        List<Poster> posters = (List<Poster>) posterDAO.findAll();
        return posters;
    }
}
