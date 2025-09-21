package com.example.cinemasystemclient.schemas;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Comment implements Serializable {
    private int id;
    private String body;
    private LocalDateTime creationTime;
    private User user;
    private Poster poster;

    public Comment() {

    }

    public Comment(int id, String body) {
        this.id = id;
        this.body = body;
        creationTime = LocalDateTime.now();
    }

    public Comment(int id, String body, LocalDateTime creationTime) {
        this.id = id;
        this.body = body;
        this.creationTime = creationTime;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public void setCreationTime(LocalDateTime creationTime) {
        this.creationTime = creationTime;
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

    public String getBody() {
        return body;
    }

    public LocalDateTime getCreationTime() {
        return creationTime;
    }

    public User getUser() {
        return user;
    }

    public Poster getPoster() {
        return poster;
    }
}
