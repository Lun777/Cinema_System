package com.server.service;

import com.server.DAO.MovieDAO;
import com.server.schemas.Movie;

import java.util.List;

public class MovieService implements Service<Movie> {
    private final MovieDAO movieDAO = new MovieDAO();

    @Override
    public Movie findObjectId(int id) {
        Movie movie = (Movie) movieDAO.findById(id);
        return movie;
    }

    public Movie findObjectTitle(String title) {
        Movie movie = (Movie) movieDAO.findByTitle(title);
        return movie;
    }

    @Override
    public void saveObject(Movie movie) {
        movieDAO.save(movie);
    }

    @Override
    public void deleteObject(Movie movie) {
        movieDAO.delete(movie);
    }

    @Override
    public void updateObject(Movie movie) {
        movieDAO.update(movie);
    }

    @Override
    public List<Movie> findAllObjects() {
        List<Movie> movies = (List<Movie>) movieDAO.findAll();
        return movies;
    }

    public List<Movie> findAllFreeMovies() {
        List<Movie> movies = (List<Movie>) movieDAO.findFreeMovies();
        return movies;
    }
}
