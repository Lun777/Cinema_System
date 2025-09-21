package com.example.cinemasystemclient.schemas;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Movie implements Serializable {
    private int id;
    private String title;
    private int duration;
    private LocalDate releaseDate;
    private String director;
    private Genre genre;
    private Poster poster;
    private List<Seance> seances;

    public Movie() {

    }

    public Movie(int id, String title, int duration, LocalDate releaseDate, String director) {
        this.id = id;
        this.title = title;
        this.duration = duration;
        this.releaseDate = releaseDate;
        this.director = director;
        poster = new Poster();
        seances = new ArrayList<>();
    }

    public Movie(Movie movie) {
        this.id = movie.id;
        this.title = movie.title;
        this.duration = movie.duration;
        this.releaseDate = movie.releaseDate;
        this.director = movie.director;
        this.genre = movie.genre;
        this.poster = movie.poster;
        this.seances = movie.seances;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    public void setDirector(String director) {
        this.director = director;
    }

    public void setGenre(Genre genre) {
        this.genre = genre;
    }

    public void setPoster(Poster poster) {
        this.poster = poster;
    }

    public void addPoster(Poster newPoster) {
        newPoster.setMovie(this);
        poster = newPoster;
    }

    public void setSeances(List<Seance> seances) {
        this.seances = seances;
    }

    public void addSeance(Seance seance) {
        seance.setMovie(this);
        seances.add(seance);
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getDuration() {
        return duration;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public String getDirector() {
        return director;
    }

    public Genre getGenre() { return genre; }

    public Poster getPoster() {
        return poster;
    }

    public List<Seance> getSeances() {
        return seances;
    }
}
