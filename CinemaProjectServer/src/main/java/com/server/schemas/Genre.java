package com.server.schemas;

import com.google.gson.annotations.Expose;
import jakarta.persistence.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "genre")
public class Genre implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;
    @Column(name = "genre_name")
    private String genreName;
    @Expose(serialize = false)
    @OneToMany(mappedBy = "genre", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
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
