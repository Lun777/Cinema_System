package com.example.cinemasystemclient.controllers;

import com.example.cinemasystemclient.schemas.User;
import com.example.cinemasystemclient.utility.Request;
import com.example.cinemasystemclient.utility.Response;
import com.example.cinemasystemclient.utility.adapters.LocalDateAdapter;
import com.example.cinemasystemclient.utility.adapters.LocalDateTimeAdapter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Header {
    @FXML
    private HBox root;
    @FXML
    private StackPane adminPanel;
    @FXML
    private AnchorPane adminPanelPane;
    @FXML
    private AnchorPane schedulePane;
    @FXML
    private AnchorPane postersPane;
    @FXML
    private AnchorPane accPane;
    @FXML
    private AnchorPane logoutPane;
    @FXML
    private StackPane schedule;
    @FXML
    private StackPane posters;
    @FXML
    private StackPane acc;
    @FXML
    private StackPane logout;

    private Gson gson;
    private Request request;
    private Response response;
    private User user;

    private void configureViewBasedOnRole() {
        if ("Admin".equals(user.getRole())) {
            adminPanel.setVisible(true);
//            schedule.setVisible(true);
            root.getChildren().remove(schedule);
            root.getChildren().remove(posters);
            root.getChildren().remove(acc);
//            posters.setVisible(false);
//            acc.setVisible(false);
            logout.setVisible(true);
        } else if ("Worker".equals(user.getRole())) {
            root.getChildren().remove(adminPanel);
            root.getChildren().remove(posters);
            root.getChildren().remove(acc);
//            adminPanel.setVisible(false);
            schedule.setVisible(true);
//            posters.setVisible(false);
//            acc.setVisible(false);
            logout.setVisible(true);
        } else if ("User".equals(user.getRole())) {
            root.getChildren().remove(adminPanel);
//            adminPanel.setVisible(false);
            schedule.setVisible(true);
            posters.setVisible(true);
            acc.setVisible(true);
            logout.setVisible(true);
        } else {
            adminPanel.setVisible(false);
            schedule.setVisible(false);
            posters.setVisible(false);
            acc.setVisible(false);
            logout.setVisible(false);
        }
    }

    public void setUser(User user) {
        this.user = user;
        configureViewBasedOnRole();
    }

    public User getUser() {
        return user;
    }

    @FXML
    public void initialize() {
        gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
        request = new Request();
        response = new Response();
    }

    @FXML
    private void onMouseEntered(MouseEvent event) {
        AnchorPane source = (AnchorPane) event.getSource();
        source.setOpacity(0.7);
    }

    @FXML
    private void onMouseExited(MouseEvent event) {
        AnchorPane source = (AnchorPane) event.getSource();
        source.setOpacity(1.0);
    }

    public void getAdminPanelPane(MouseEvent mouseEvent) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/admin_panel.fxml"));
        Parent root = loader.load();
        AdminPanel controller = loader.getController();
        controller.setUser(this.getUser());
        Stage stage = (Stage) adminPanelPane.getScene().getWindow();
        stage.setResizable(false);
        Scene newScene = new Scene(root);
        stage.setScene(newScene);
    }

    public void getSchedulePage(MouseEvent mouseEvent) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/schedule.fxml"));
        Parent root = loader.load();
        Schedule controller = loader.getController();
        controller.setUser(this.getUser());
        Stage stage = (Stage) schedulePane.getScene().getWindow();
        stage.setResizable(false);
        Scene newScene = new Scene(root);
        stage.setScene(newScene);
    }

    public void getPostersPane(MouseEvent mouseEvent) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/posters.fxml"));
        Parent root = loader.load();
        Posters controller = loader.getController();
        controller.setUser(this.getUser());
        Stage stage = (Stage) postersPane.getScene().getWindow();
        stage.setResizable(false);
        Scene newScene = new Scene(root);
        stage.setScene(newScene);
    }

    public void getAccPage(MouseEvent mouseEvent) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/personal_account.fxml"));
        Parent root = loader.load();
        PersonalAccount controller = loader.getController();
        controller.setUser(this.getUser());
        Stage stage = (Stage) accPane.getScene().getWindow();
        stage.setResizable(false);
        Scene newScene = new Scene(root);
        stage.setScene(newScene);
    }

    public void getLogoutPage(MouseEvent mouseEvent) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/login.fxml"));
        Parent root = loader.load();
        Stage stage = (Stage) logoutPane.getScene().getWindow();
        stage.setResizable(false);
        Scene newScene = new Scene(root);
        stage.setScene(newScene);
    }

}
