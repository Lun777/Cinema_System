package com.example.cinemasystemclient.controllers;

import com.example.cinemasystemclient.enums.RequestType;
import com.example.cinemasystemclient.enums.ResponseStatus;
import com.example.cinemasystemclient.schemas.Comment;
import com.example.cinemasystemclient.schemas.Poster;
import com.example.cinemasystemclient.schemas.User;
import com.example.cinemasystemclient.utility.ClientSocket;
import com.example.cinemasystemclient.utility.Request;
import com.example.cinemasystemclient.utility.Response;
import com.example.cinemasystemclient.utility.adapters.LocalDateAdapter;
import com.example.cinemasystemclient.utility.adapters.LocalDateTimeAdapter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class CommentsSection {
    public VBox commentsList;
    public ImageView currUserImage;
    public TextArea textArea;
    public Button saveButton;

    private List<Comment> comments;
    private Poster poster;
    private User user;
    private Gson gson;
    private Request request;
    private Response response;
    private BufferedReader in;
    private PrintWriter out;
    private FXMLLoader loader;
    private CommentItem itemController;

    public void initialize() {
        gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
        request = new Request();
        response = new Response();
        in = ClientSocket.getInstance().getIn();
        out = ClientSocket.getInstance().getOut();
        saveButton.setDisable(true);
        textArea.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.equals("")) {
                saveButton.setDisable(true);
            } else {
                saveButton.setDisable(false);
            }
        });
    }

    public void setUser(User user) {
        this.user = user;
        currUserImage.setImage(new Image(user.getUserData().getIconURL()));
    }

    public User getUser() {
        return user;
    }

    public void setPoster(Poster poster) {
        this.poster = poster;
    }

    public Poster getPoster() {
        return poster;
    }

    public void setComments(List<Comment> comments) {
        this.comments = comments;
        for (Comment comment : comments) {
            loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/comment-item.fxml"));
            try {
                Node commentNode = loader.load();
                itemController = loader.getController();
                itemController.setComment(comment);
                commentsList.getChildren().add(commentNode);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public List<Comment> getComments() {
        return comments;
    }

    public void saveComment(ActionEvent actionEvent) {
        try {
            Comment comment = new Comment();
            comment.setCreationTime(LocalDateTime.now());
            comment.setBody(textArea.getText());
            comment.setUser(user);
            comment.setPoster(poster);
            request.setRequestType(RequestType.INSERT_COMMENT);
            request.setRequestMessage(gson.toJson(comment));
            System.out.println(gson.toJson(comment));
            System.out.println(request);
            out.println(gson.toJson(request));
            out.flush();
            String answer = in.readLine();
            response = gson.fromJson(answer, Response.class);
            if (response.getResponseStatus() == ResponseStatus.OK) {
                loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/comment-item.fxml"));
                Node commentNode = loader.load();
                itemController = loader.getController();
                comment.setPoster(null);
                itemController.setComment(comment);
                comments.add(comment);
                commentsList.getChildren().add(commentNode);
                textArea.setText("");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
