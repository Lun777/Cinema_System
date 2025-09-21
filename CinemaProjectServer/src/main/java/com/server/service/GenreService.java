package com.server.service;

import com.server.DAO.GenreDAO;
import com.server.schemas.Genre;

import java.util.List;

public class GenreService implements Service<Genre> {
    private final GenreDAO genreDAO = new GenreDAO();

    @Override
    public Genre findObjectId(int id) {
        Genre genre = (Genre) genreDAO.findById(id);
        return genre;
    }

    public Genre findObjectName(String name) {
        Genre genre = (Genre) genreDAO.findByName(name);
        return genre;
    }

    @Override
    public void saveObject(Genre genre) {
        genreDAO.save(genre);
    }

    @Override
    public void deleteObject(Genre genre) {
        genreDAO.delete(genre);
    }

    @Override
    public void updateObject(Genre genre) {
        genreDAO.update(genre);
    }

    @Override
    public List<Genre> findAllObjects() {
        List<Genre> genre = (List<Genre>) genreDAO.findAll();
        return genre;
    }
}
