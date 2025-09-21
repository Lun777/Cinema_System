package com.example.cinemasystemclient.controllers.CRUD;

import com.example.cinemasystemclient.controllers.AdminPanel;
import com.example.cinemasystemclient.enums.RequestType;
import com.example.cinemasystemclient.enums.ResponseStatus;
import com.example.cinemasystemclient.schemas.CinemaRoom;
import com.example.cinemasystemclient.utility.ClientSocket;
import com.example.cinemasystemclient.utility.Request;
import com.example.cinemasystemclient.utility.Response;
import com.example.cinemasystemclient.utility.adapters.LocalDateAdapter;
import com.example.cinemasystemclient.utility.adapters.LocalDateTimeAdapter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class AddCinemaRoom {
    @FXML
    private TextField cinemaRoomNameField;
    @FXML
    private ComboBox seatsNumberBox;
    @FXML
    private Button cancelButton;
    @FXML
    private Button addButton;

    @FXML
    public void initialize() {
        for (int i = 1; i <= 27; i++) {
            seatsNumberBox.getItems().add(String.valueOf(i * 9));
        }
        seatsNumberBox.setValue(seatsNumberBox.getItems().get(5));
    }

    public void closeModal(ActionEvent actionEvent) {
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        stage.close();
    }

    public void addCinemaRoom(ActionEvent actionEvent) {
        if (cinemaRoomNameField.getText().isEmpty()) {
            AdminPanel.showErrorModal("Пустое поле", "Все поля должны быть заполнены!");
            return;
        }

        CinemaRoom cinemaRoom = new CinemaRoom();
        cinemaRoom.setCinemaRoomName(cinemaRoomNameField.getText());
        cinemaRoom.setTotalSeats(Integer.parseInt(seatsNumberBox.getValue().toString()));

        try {
            Gson gson = new GsonBuilder()
                    .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                    .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                    .create();
            Request request = new Request();
            request.setRequestMessage(gson.toJson(cinemaRoom));
            request.setRequestType(RequestType.ADD_CINEMA_ROOM);
            ClientSocket.getInstance().getOut().println(gson.toJson(request));
            ClientSocket.getInstance().getOut().flush();

            String answer = ClientSocket.getInstance().getIn().readLine();
            Response response = gson.fromJson(answer, Response.class);

            if (response.getResponseStatus() == ResponseStatus.UNIQUE_RESULT_ERROR) {
                AdminPanel.showErrorModal("Ошибка уникальности", "Кинозал с таким названием уже существует");
                return;
            }
            if (response.getResponseStatus() == ResponseStatus.ERROR) {
                AdminPanel.showErrorModal("Ошибка сервера", response.getResponseMessage());
                return;
            }
            if (response.getResponseStatus() == ResponseStatus.OK) {
                AdminPanel.showSuccessModal("Добавление кинозала", "Кинозал успешно добавлен!");
                closeModal(actionEvent);
            }
        } catch (IOException e) {
            AdminPanel.showErrorModal("Непредвиденная ошибка", e.getMessage());
        }
    }
}
