package com.example.cinemasystemclient.schemas;

import java.io.Serializable;

public class Rating implements Serializable {
    private int id;
    private boolean isLike;
    private User user;
    private Poster poster;

    public Rating() {

    }

    public Rating(int id, boolean isLike) {
        this.id = id;
        this.isLike = isLike;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setLike(boolean like) {
        isLike = like;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setPoster(Poster poster) {
        this.poster = poster;
    }

    public int getId() {
        return id;
    }

    public boolean isLike() {
        return isLike;
    }

    public User getUser() {
        return user;
    }

    public Poster getPoster() {
        return poster;
    }
}
