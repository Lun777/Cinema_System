package com.example.cinemasystemclient.controllers;

import com.example.cinemasystemclient.schemas.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class AdminPanel {
    @FXML
    private BorderPane root;
    @FXML
    private Label addUserButton;
    @FXML
    private Label blockUserButton;
    @FXML
    private Label deleteUserButton;
    @FXML
    private Label addGenreButton;
    @FXML
    private Label updateGenreButton;
    @FXML
    private Label deleteGenreButton;
    @FXML
    private Label addFilmButton;
    @FXML
    private Label updateFilmButton;
    @FXML
    private Label deleteFilmButton;
    @FXML
    private Label addPosterButton;
    @FXML
    private Label updatePosterButton;
    @FXML
    private Label deletePosterButton;
    @FXML
    private Label addSeanceButton;
    @FXML
    private Label updateSeanceButton;
    @FXML
    private Label deleteSeanceButton;
    @FXML
    private Label addCinemaRoomButton;
    @FXML
    private Label updateCinemaRoomButton;
    @FXML
    private Label deleteCinemaRoomButton;

    private User user;
    private Header headerController;

    @FXML
    public void initialize() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/header.fxml"));
        Node headerNode = loader.load();
        headerController = loader.getController();
        root.setTop(headerNode);
    }

    public void setUser(User user) {
        this.user = user;
        headerController.setUser(user);
    }

    public void showModalWindow(String fxmlFilePath, String windowTitle) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFilePath));
            Pane root = loader.load();

            Stage modalStage = new Stage();
            modalStage.initModality(Modality.APPLICATION_MODAL); // Делаем его модальным
            modalStage.setTitle(windowTitle); // Устанавливаем заголовок окна
            modalStage.setScene(new Scene(root)); // Устанавливаем сцену

            modalStage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void openAddUserModal(MouseEvent mouseEvent) {
        showModalWindow("/com/example/cinemasystemclient/CRUD/add_user.fxml", "Добавление пользователя");
    }

    public void openBlockUserModal(MouseEvent mouseEvent) {
        showModalWindow("/com/example/cinemasystemclient/CRUD/block_user.fxml", "Блокировка пользователя");
    }

    public void openDeleteUserModal(MouseEvent mouseEvent) {
        showModalWindow("/com/example/cinemasystemclient/CRUD/delete_user.fxml", "Удаление пользователя");
    }

    public void openAddGenreModal(MouseEvent mouseEvent) {
        showModalWindow("/com/example/cinemasystemclient/CRUD/add_genre.fxml", "Добавление жанра");
    }

    public void openUpdateGenreModal(MouseEvent mouseEvent) {
        showModalWindow("/com/example/cinemasystemclient/CRUD/edit_genre.fxml", "Изменение жанра");
    }

    public void openDeleteGenreModal(MouseEvent mouseEvent) {
        showModalWindow("/com/example/cinemasystemclient/CRUD/delete_genre.fxml", "Удаление жанра");
    }

    public void openAddFilmModal(MouseEvent mouseEvent) {
        showModalWindow("/com/example/cinemasystemclient/CRUD/add_movie.fxml", "Добавление фильма");
    }

    public void openUpdateFilmModal(MouseEvent mouseEvent) {
        showModalWindow("/com/example/cinemasystemclient/CRUD/edit_movie.fxml", "Изменение фильма");
    }

    public void openDeleteFilmModal(MouseEvent mouseEvent) {
        showModalWindow("/com/example/cinemasystemclient/CRUD/delete_movie.fxml", "Удаление фильма");
    }

    public void openAddPosterModal(MouseEvent mouseEvent) {
        showModalWindow("/com/example/cinemasystemclient/CRUD/add_poster.fxml", "Добавление афиши");
    }

    public void openUpdatePosterModal(MouseEvent mouseEvent) {
        showModalWindow("/com/example/cinemasystemclient/CRUD/edit_poster.fxml", "Изменение афиши");
    }

    public void openDeletePosterModal(MouseEvent mouseEvent) {
        showModalWindow("/com/example/cinemasystemclient/CRUD/delete_poster.fxml", "Удаление афиши");
    }

    public void openAddSeanceModal(MouseEvent mouseEvent) {
        showModalWindow("/com/example/cinemasystemclient/CRUD/add_session.fxml", "Добавление сеанса");
    }

    public void openUpdateSeanceModal(MouseEvent mouseEvent) {
        showModalWindow("/com/example/cinemasystemclient/CRUD/edit_session.fxml", "Изменение сеанса");
    }

    public void openDeleteSeanceModal(MouseEvent mouseEvent) {
        showModalWindow("/com/example/cinemasystemclient/CRUD/delete_session.fxml", "Удаление сеанса");
    }

    public void openAddCinemaRoomModal(MouseEvent mouseEvent) {
        showModalWindow("/com/example/cinemasystemclient/CRUD/add_cinema_room.fxml", "Добавление кинозала");
    }

    public void openUpdateCinemaRoomModal(MouseEvent mouseEvent) {
        showModalWindow("/com/example/cinemasystemclient/CRUD/edit_cinema_room.fxml", "Изменение кинозала");
    }

    public void openDeleteCinemaRoomModal(MouseEvent mouseEvent) {
        showModalWindow("/com/example/cinemasystemclient/CRUD/delete_cinema_room.fxml", "Удаление кинозала");
    }

    public static void showErrorModal(String headerText, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setResizable(false);
        alert.initModality(Modality.APPLICATION_MODAL);
        alert.setTitle("Ошибка");
        alert.setHeaderText(headerText);
        alert.setContentText(message);

        alert.showAndWait();
    }

    public static void showSuccessModal(String headerText, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.setResizable(false);
        alert.initModality(Modality.APPLICATION_MODAL);
        alert.setTitle("Успех");
        alert.setHeaderText(headerText);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
