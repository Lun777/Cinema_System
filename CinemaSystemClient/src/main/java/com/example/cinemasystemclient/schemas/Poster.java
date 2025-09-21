package com.example.cinemasystemclient.schemas;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Poster implements Serializable {
    private int id;
    private String posterURL;
    private String description;
    private int likes;
    private int dislikes;
    private Movie movie;
    private List<Rating> ratings;
    private List<Comment> comments;

    public Poster() {

    }

    public Poster(int id, String posterURL, String description) {
        this.id = id;
        this.posterURL = posterURL;
        this.description = description;
        ratings = new ArrayList<>();
        comments = new ArrayList<>();
    }

    public Poster(Poster poster) {
        this.id = poster.id;
        this.posterURL = poster.posterURL;
        this.description = poster.description;
        this.likes = poster.likes;
        this.dislikes = poster.dislikes;
        this.movie = new Movie(poster.movie);
        this.ratings = poster.ratings;
        this.comments = poster.comments;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setPosterURL(String posterURL) {
        this.posterURL = posterURL;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setLikes(int likes) {
        this.likes = likes;
    }

    public void setDislikes(int dislikes) {
        this.dislikes = dislikes;
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
    }

    public void setRatings(List<Rating> ratings) {
        this.ratings = ratings;
    }

    public void addRating(Rating rating) {
        rating.setPoster(this);
        ratings.add(rating);
    }

    public void setComments(List<Comment> comments) {
        this.comments = comments;
    }

    public void addComment(Comment comment) {
        comment.setPoster(this);
        comments.add(comment);
    }

    public int getId() {
        return id;
    }

    public String getPosterURL() {
        return posterURL;
    }

    public String getDescription() {
        return description;
    }

    public int getLikes() {
        return likes;
    }

    public int getDislikes() {
        return dislikes;
    }

    public int getDiff() {
        return likes - dislikes;
    }

    public Movie getMovie() {
        return movie;
    }

    public List<Rating> getRatings() {
        return ratings;
    }

    public List<Comment> getComments() {
        return comments;
    }
}
