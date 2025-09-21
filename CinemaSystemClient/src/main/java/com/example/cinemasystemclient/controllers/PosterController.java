package com.example.cinemasystemclient.controllers;

import com.example.cinemasystemclient.schemas.Poster;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class PosterController {
    @FXML
    private Label rating;
    @FXML
    private Label indexNumber;
    @FXML
    private ImageView image;
    @FXML
    private Label title;
    @FXML
    private Label genre;
    @FXML
    private Label director;
    @FXML
    private Label releaseDate;
    @FXML
    private Label description;

    public void setPosterData(Poster poster, int index) {
        indexNumber.setText(String.valueOf(index));
        image.setImage(new Image(poster.getPosterURL(), true));
        image.setCache(true);
        title.setText(poster.getMovie().getTitle());
        genre.setText(genre.getText() + poster.getMovie().getGenre().getGenreName());
        director.setText(director.getText() + poster.getMovie().getDirector());
        releaseDate.setText(releaseDate.getText() + poster.getMovie().getReleaseDate());
        description.setText(poster.getDescription());
        rating.setText(String.valueOf(poster.getLikes() - poster.getDislikes()));
    }
}
