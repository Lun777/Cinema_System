package com.example.cinemasystemclient.controllers;

import com.example.cinemasystemclient.enums.RequestType;
import com.example.cinemasystemclient.enums.ResponseStatus;
import com.example.cinemasystemclient.schemas.Poster;
import com.example.cinemasystemclient.schemas.Rating;
import com.example.cinemasystemclient.schemas.User;
import com.example.cinemasystemclient.utility.ClientSocket;
import com.example.cinemasystemclient.utility.Request;
import com.example.cinemasystemclient.utility.Response;
import com.example.cinemasystemclient.utility.adapters.LocalDateAdapter;
import com.example.cinemasystemclient.utility.adapters.LocalDateTimeAdapter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class PosterPage {
    @FXML
    private FontAwesomeIcon dislikeIcon;
    @FXML
    private FontAwesomeIcon likeIcon;
    @FXML
    private BorderPane root;
    @FXML
    private Label likes;
    @FXML
    private Label dislikes;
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
    @FXML
    private AnchorPane commentPane;

    private User user;
    private Poster poster;
    private Rating rating;
    private FXMLLoader loader;
    private Header headerController;
    private CommentsSection commentsSectionController;
    private Gson gson;
    private Request request;
    private Response response;
    private BufferedReader in;
    private PrintWriter out;

    public void initialize() {
        try {
            loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/header.fxml"));
            Node headerNode = loader.load();
            headerController = loader.getController();
            root.setTop(headerNode);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void setPosterData(Poster poster) {
        try {
            this.poster = poster;
            image.setImage(new Image(poster.getPosterURL(), true));
            image.setCache(true);
            title.setText(poster.getMovie().getTitle());
            genre.setText(genre.getText() + poster.getMovie().getGenre().getGenreName());
            director.setText(director.getText() + poster.getMovie().getDirector());
            releaseDate.setText(releaseDate.getText() + poster.getMovie().getReleaseDate());
            description.setText(poster.getDescription());

            gson = new GsonBuilder()
                    .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                    .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                    .create();
            request = new Request();
            response = new Response();
            in = ClientSocket.getInstance().getIn();
            out = ClientSocket.getInstance().getOut();
            request.setRequestType(RequestType.GET_USER_RATING);
            request.setRequestMessage(gson.toJson(poster));
            out.println(gson.toJson(request));
            out.flush();

            String answer = in.readLine();
            response = gson.fromJson(answer, Response.class);

            if (response.getResponseStatus() == ResponseStatus.OK) {
                rating = gson.fromJson(response.getResponseMessage(), Rating.class);
                if (rating.isLike()) {
                    likeIcon.setGlyphName("THUMBS_UP");
                } else {
                    dislikeIcon.setGlyphName("THUMBS_DOWN");
                }
            }

            likes.setText(String.valueOf(poster.getLikes()));
            dislikes.setText(String.valueOf(poster.getDislikes()));
            try {
                loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/comments-section.fxml"));
                Node commentSectionNode = loader.load();
                commentsSectionController = loader.getController();
                commentsSectionController.setUser(user);
                commentsSectionController.setPoster(poster);
                commentsSectionController.setComments(poster.getComments());
                commentPane.getChildren().add(commentSectionNode);
            } catch (IOException e) {
                e.printStackTrace();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Poster getPoster() {
        return poster;
    }

    public void setUser(User user) {
        this.user = user;
        headerController.setUser(user);
    }
    public User getUser() {
        return user;
    }

    public void likeClicked(MouseEvent mouseEvent) {
        try {
            if (likeIcon.getGlyphName().equals("THUMBS_UP")) {
                    request.setRequestType(RequestType.DELETE_USER_RATING);
                    request.setRequestMessage(gson.toJson(rating));
                    out.println(gson.toJson(request));
                    out.flush();
                    String answer = in.readLine();
                    response = gson.fromJson(answer, Response.class);
                    if (response.getResponseStatus() == ResponseStatus.OK) {
                        likeIcon.setGlyphName("THUMBS_ALT_UP");
                        poster.setLikes(poster.getLikes() - 1);
                        likes.setText(String.valueOf(poster.getLikes()));
                        rating = null;
                    }
            } else {
                if (dislikeIcon.getGlyphName().equals("THUMBS_DOWN")) {
                    rating.setLike(true);
                    request.setRequestType(RequestType.UPDATE_USER_RATING);
                    request.setRequestMessage(gson.toJson(rating));
                    out.println(gson.toJson(request));
                    out.flush();
                    String answer = in.readLine();
                    response = gson.fromJson(answer, Response.class);
                    if (response.getResponseStatus() == ResponseStatus.OK) {
                        likeIcon.setGlyphName("THUMBS_UP");
                        dislikeIcon.setGlyphName("THUMBS_ALT_DOWN");
                        poster.setLikes(poster.getLikes() + 1);
                        poster.setDislikes(poster.getDislikes() - 1);
                        likes.setText(String.valueOf(poster.getLikes()));
                        dislikes.setText(String.valueOf(poster.getDislikes()));
                    } else {
                        rating.setLike(false);
                    }
                } else {
                    rating = new Rating();
                    rating.setLike(true);
                    rating.setUser(user);
                    rating.setPoster(poster);
                    request.setRequestType(RequestType.INSERT_USER_RATING);
                    request.setRequestMessage(gson.toJson(rating));
                    out.println(gson.toJson(request));
                    out.flush();
                    String answer = in.readLine();
                    response = gson.fromJson(answer, Response.class);
                    if (response.getResponseStatus() == ResponseStatus.OK) {
                        rating = gson.fromJson(response.getResponseMessage(), Rating.class);
                        likeIcon.setGlyphName("THUMBS_UP");
                        poster.setLikes(poster.getLikes() + 1);
                        likes.setText(String.valueOf(poster.getLikes()));
                    } else {
                        rating.setLike(false);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void dislikeClicked(MouseEvent mouseEvent) {
        try {
            if (dislikeIcon.getGlyphName().equals("THUMBS_DOWN")) {
                request.setRequestType(RequestType.DELETE_USER_RATING);
                request.setRequestMessage(gson.toJson(rating));
                out.println(gson.toJson(request));
                out.flush();
                String answer = in.readLine();
                response = gson.fromJson(answer, Response.class);
                if (response.getResponseStatus() == ResponseStatus.OK) {
                    dislikeIcon.setGlyphName("THUMBS_ALT_DOWN");
                    poster.setDislikes(poster.getDislikes() - 1);
                    dislikes.setText(String.valueOf(poster.getDislikes()));
                    rating = null;
                }
            } else {
                if (likeIcon.getGlyphName().equals("THUMBS_UP")) {
                    rating.setLike(false);
                    request.setRequestType(RequestType.UPDATE_USER_RATING);
                    request.setRequestMessage(gson.toJson(rating));
                    out.println(gson.toJson(request));
                    out.flush();
                    String answer = in.readLine();
                    response = gson.fromJson(answer, Response.class);
                    if (response.getResponseStatus() == ResponseStatus.OK) {
                        dislikeIcon.setGlyphName("THUMBS_DOWN");
                        likeIcon.setGlyphName("THUMBS_ALT_UP");
                        poster.setDislikes(poster.getDislikes() + 1);
                        poster.setLikes(poster.getLikes() - 1);
                        dislikes.setText(String.valueOf(poster.getDislikes()));
                        likes.setText(String.valueOf(poster.getLikes()));
                    } else {
                        rating.setLike(true);
                    }
                } else {
                    rating = new Rating();
                    rating.setLike(false);
                    rating.setUser(user);
                    rating.setPoster(poster);
                    request.setRequestType(RequestType.INSERT_USER_RATING);
                    request.setRequestMessage(gson.toJson(rating));
                    out.println(gson.toJson(request));
                    out.flush();
                    String answer = in.readLine();
                    response = gson.fromJson(answer, Response.class);
                    if (response.getResponseStatus() == ResponseStatus.OK) {
                        rating = gson.fromJson(response.getResponseMessage(), Rating.class);
                        dislikeIcon.setGlyphName("THUMBS_DOWN");
                        poster.setDislikes(poster.getDislikes() + 1);
                        dislikes.setText(String.valueOf(poster.getDislikes()));
                    } else {
                        rating.setLike(true);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
