package com.example.cinemasystemclient.schemas;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class User implements Serializable {
    private int id;
    private String login;
    private String password;
    private String role;
    private boolean isBlocked;
    private UserData userData;
    private List<Rating> ratings;
    private List<Comment> comments;
    private List<SeatReservation> seatReservations;
    private List<Ticket> tickets;

    public User() {

    }

    public User(int id, String login, String password, String role) {
        this.id = id;
        this.login = login;
        this.password = password;
        this.role = role;
        isBlocked = false;
        ratings = new ArrayList<>();
        comments = new ArrayList<>();
        seatReservations = new ArrayList<>();
        tickets = new ArrayList<>();
    }

    public User(int id, String login, String password, String role, boolean isBlocked) {
        this.id = id;
        this.login = login;
        this.password = password;
        this.role = role;
        this.isBlocked = isBlocked;
        ratings = new ArrayList<>();
        comments = new ArrayList<>();
        seatReservations = new ArrayList<>();
        tickets = new ArrayList<>();
    }

    public User(User user) {
        this.id = user.id;
        this.login = user.login;
        this.password = user.password;
        this.role = user.role;
        this.isBlocked = user.isBlocked;
        this.userData = user.userData;
        this.ratings = user.ratings;
        this.comments = user.comments;
        this.seatReservations = user.seatReservations;
        this.tickets = user.tickets;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setBlocked(boolean blocked) {
        isBlocked = blocked;
    }

    public void setUserData(UserData userData) {
        this.userData = userData;
    }

    public void setRatings(List<Rating> ratings) {
        this.ratings = ratings;
    }

    public void addRating(Rating rating) {
        rating.setUser(this);
        ratings.add(rating);
    }

    public void setComments(List<Comment> comments) {
        this.comments = comments;
    }

    public void addComment(Comment comment) {
        comment.setUser(this);
        comments.add(comment);
    }

    public void setSeatReservations(List<SeatReservation> seatReservations) {
        this.seatReservations = seatReservations;
    }

    public void addSeatReservation(SeatReservation seatReservation) {
        seatReservation.setUser(this);
        seatReservations.add(seatReservation);
    }

    public void setTickets(List<Ticket> tickets) {
        this.tickets = tickets;
    }

    public void addTicket(Ticket ticket) {
        ticket.setUser(this);
        tickets.add(ticket);
    }

    public int getId() {
        return id;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public boolean isBlocked() {
        return isBlocked;
    }

    public UserData getUserData() {
        return userData;
    }

    public List<Rating> getRatings() {
        return ratings;
    }

    public List<Comment> getComments() {
        return comments;
    }

    public List<SeatReservation> getSeatReservations() {
        return seatReservations;
    }

    public List<Ticket> getTickets() {
        return tickets;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", login='" + login + '\'' +
                ", password='" + password + '\'' +
                ", role='" + role + '\'' +
                ", isBlocked=" + isBlocked +
                ", userData=" + userData +
                ", ratings=" + ratings +
                ", comments=" + comments +
                ", seatReservations=" + seatReservations +
                ", tickets=" + tickets +
                '}';
    }
}
