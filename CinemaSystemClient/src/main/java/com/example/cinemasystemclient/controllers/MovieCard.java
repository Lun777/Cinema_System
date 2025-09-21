package com.example.cinemasystemclient.controllers;

import com.example.cinemasystemclient.schemas.Poster;
import com.example.cinemasystemclient.schemas.Seance;
import com.example.cinemasystemclient.schemas.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

import java.io.IOException;

public class MovieCard {
    @FXML
    private ImageView image;
    @FXML
    private Label title;
    @FXML
    private Label genre;
    @FXML
    private Label duration;
    @FXML
    private HBox seancesInfoList;

    private FXMLLoader loader;

    private User user;
    private Poster poster;

    public void setUser(User user) {
        this.user = user;
    }

    public User getUser() {
        return user;
    }

    public void setPosterData(Poster poster) {
        this.poster = poster;
        image.setImage(new Image(poster.getPosterURL(), true));
        title.setText(poster.getMovie().getTitle());
        genre.setText(genre.getText() + poster.getMovie().getGenre().getGenreName());
        duration.setText(String.valueOf(poster.getMovie().getDuration()) + " мин");
        for (Seance seance : poster.getMovie().getSeances()) {
            loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/seance-info.fxml"));
            try {
                Node posterNode = loader.load();
                SeanceInfo controller = loader.getController();
                controller.setUser(user);
                controller.setMovie(poster.getMovie());
                controller.setSeanceData(seance);
                posterNode.setId(String.valueOf(poster.getMovie().getId()));
                seancesInfoList.getChildren().add(posterNode);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
