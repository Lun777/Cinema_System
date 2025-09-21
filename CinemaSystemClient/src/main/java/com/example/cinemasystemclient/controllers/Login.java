package com.example.cinemasystemclient.controllers;

import com.example.cinemasystemclient.enums.RequestType;
import com.example.cinemasystemclient.enums.ResponseStatus;
import com.example.cinemasystemclient.schemas.User;
import com.example.cinemasystemclient.utility.ClientSocket;
import com.example.cinemasystemclient.utility.Request;
import com.example.cinemasystemclient.utility.Response;
import com.example.cinemasystemclient.utility.adapters.LocalDateAdapter;
import com.example.cinemasystemclient.utility.adapters.LocalDateTimeAdapter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Paint;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Login {
    @FXML
    private Hyperlink toRegisterLink;
    @FXML
    private Button loginButton;
    @FXML
    private PasswordField passField;
    @FXML
    private TextField loginField;
    @FXML
    private Label loginErrLabel;
    @FXML
    private Label passErrLabel;
    @FXML
    private Label serverErrLabel;

    public void changeErrFieldState(boolean isError, TextField tf, Label l, String lText) {
        if (isError) {
            l.setText(lText);
            l.setVisible(true);
            l.setTextFill(Paint.valueOf("#FA6700"));
            tf.setStyle("-fx-background-color: transparent; -fx-border-width: 0px 0px 2px 0px; -fx-border-color: #FA6700;");
        } else {
            l.setVisible(false);
            l.setTextFill(Paint.valueOf("#000000"));
            tf.setStyle("-fx-background-color: transparent; -fx-border-width: 0px 0px 2px 0px; -fx-border-color: #0598FF;");
        }
    }

    public void loginPressed(ActionEvent event) throws IOException {
        User user = new User();
        if (loginField.getText().isBlank()) {
            changeErrFieldState(true, loginField, loginErrLabel, "Заполните логин");
            return;
        } else {
            changeErrFieldState(false, loginField, loginErrLabel, "");
            user.setLogin(loginField.getText());
        }

        if (passField.getText().isBlank()) {
            changeErrFieldState(true, passField, passErrLabel, "Заполните пароль");
            return;
        } else {
            changeErrFieldState(false, passField, passErrLabel, "");
            user.setPassword(passField.getText());
        }
        Gson gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
        Request request = new Request();
        request.setRequestMessage(gson.toJson(user));
        request.setRequestType(RequestType.LOGIN);
        ClientSocket.getInstance().getOut().println(gson.toJson(request));
        ClientSocket.getInstance().getOut().flush();
        String answer = ClientSocket.getInstance().getIn().readLine();
        Response response = gson.fromJson(answer, Response.class);
        if (response.getResponseStatus() == ResponseStatus.BAD_LOGIN) {
            changeErrFieldState(true, loginField, loginErrLabel, response.getResponseMessage());
            return;
        } else {
            changeErrFieldState(false, loginField, loginErrLabel, "");
        }

        if (response.getResponseStatus() == ResponseStatus.BAD_PASSWORD) {
            changeErrFieldState(true, passField, passErrLabel, response.getResponseMessage());
            return;
        } else {
            changeErrFieldState(false, passField, passErrLabel, "");
        }
        if (response.getResponseStatus() == ResponseStatus.USER_BLOCKED) {
            serverErrLabel.setText(response.getResponseMessage());
            serverErrLabel.setVisible(true);
        } else {
            if (response.getResponseStatus() == ResponseStatus.ERROR) {
                serverErrLabel.setText(response.getResponseMessage());
                serverErrLabel.setVisible(true);
            } else {
                serverErrLabel.setVisible(false);
                serverErrLabel.setText("");
            }
            serverErrLabel.setVisible(false);
            serverErrLabel.setText("");
        }

        if (response.getResponseStatus() == ResponseStatus.OK) {
            FXMLLoader loader;
            User currUser = gson.fromJson(response.getResponseMessage(), User.class);
            PersonalAccount accController;
            AdminPanel adminController;
            Schedule scheduleController;
            Parent root;
            if (currUser.getRole().equals("Admin")) {
                loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/admin_panel.fxml"));
                root = loader.load();
                adminController = loader.getController();
                adminController.setUser(currUser);
            } else if (currUser.getRole().equals("Worker")) {
                loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/schedule.fxml"));
                root = loader.load();
                scheduleController = loader.getController();
                scheduleController.setUser(currUser);
            } else {
                loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/personal_account.fxml"));
                root = loader.load();
                accController = loader.getController();
                accController.setUser(currUser);
            }
            Stage stage = (Stage) toRegisterLink.getScene().getWindow();
            stage.setResizable(false);
            Scene newScene = new Scene(root);
            stage.setScene(newScene);
        }
    }

    public void toRegisterPressed(ActionEvent event) throws IOException {
        Stage stage = (Stage) toRegisterLink.getScene().getWindow();
        stage.setResizable(false);
        Parent root = FXMLLoader.load(getClass().getResource("/com/example/cinemasystemclient/signup.fxml"));
        Scene newScene = new Scene(root);
        stage.setScene(newScene);
    }
}