package com.server.schemas;

import com.google.gson.annotations.Expose;
import jakarta.persistence.*;

import java.io.Serializable;

@Entity
@Table(name = "rating")
public class Rating implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;
    @Column(name = "isLike")
    private boolean isLike;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private User user;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "poster_id")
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

    @Override
    public String toString() {
        return "Rating{" +
                "id=" + id +
                ", isLike=" + isLike +
                ", user=" + user +
                '}';
    }
}
