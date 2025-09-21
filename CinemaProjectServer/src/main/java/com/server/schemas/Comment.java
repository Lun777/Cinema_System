package com.server.schemas;

import com.google.gson.annotations.Expose;
import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "poster_comment")
public class Comment implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;
    @Column(name = "body")
    private String body;
    @Column(name = "creation_time")
    private LocalDateTime creationTime;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private User user;
    @Expose(serialize = false)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "poster_id")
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

    @Override
    public String toString() {
        return "Comment{" +
                "id=" + id +
                ", body='" + body + '\'' +
                ", creationTime=" + creationTime +
                ", user=" + user +
                '}';
    }
}
