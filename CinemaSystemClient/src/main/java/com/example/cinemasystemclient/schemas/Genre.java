package com.example.cinemasystemclient.schemas;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Genre implements Serializable {
    private int id;
    private String genreName;
    private List<Movie> movies;

    public Genre() {

    }

    public Genre(int id, String genreName) {
        this.id = id;
        this.genreName = genreName;
        movies = new ArrayList<>();
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setGenreName(String genreName) {
        this.genreName = genreName;
    }

    public void setMovies(List<Movie> movies) {
        this.movies = movies;
    }

    public void addMovie(Movie movie) {
        movie.setGenre(this);
        this.movies.add(movie);
    }

    public int getId() {
        return id;
    }

    public String getGenreName() {
        return genreName;
    }

    public List<Movie> getMovies() {
        return movies;
    }
}
