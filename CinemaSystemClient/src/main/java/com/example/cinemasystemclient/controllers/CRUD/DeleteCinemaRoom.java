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
import com.google.gson.reflect.TypeToken;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DeleteCinemaRoom {
    @FXML
    private ComboBox cinemaRoomBox;
    @FXML
    private Button cancelButton;
    @FXML
    private Button deleteButton;

    private Gson gson;
    private Request request;
    private Response response;
    private BufferedReader in;
    private PrintWriter out;

    List<CinemaRoom> cinemaRooms = new ArrayList<>();

    @FXML
    public void initialize() {
        try {
            gson = new GsonBuilder()
                    .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                    .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                    .create();
            request = new Request();
            response = new Response();
            in = ClientSocket.getInstance().getIn();
            out = ClientSocket.getInstance().getOut();
            request.setRequestType(RequestType.GET_ALL_CINEMA_ROOMS);
            request.setRequestMessage("");
            out.println(gson.toJson(request));
            out.flush();

            String answer = in.readLine();
            response = gson.fromJson(answer, Response.class);

            if (response.getResponseStatus() == ResponseStatus.ERROR) {
                AdminPanel.showErrorModal("Ошибка сервера", response.getResponseMessage());
                return;
            }

            Type CinemaRoomListType = new TypeToken<List<CinemaRoom>>() {}.getType();

            cinemaRooms = gson.fromJson(response.getResponseMessage(), CinemaRoomListType);

            if (cinemaRooms.isEmpty()) {
                AdminPanel.showErrorModal("Невозможность удаления объекта", "Список кинозалов пуст");
                Stage stage = (Stage) ((Node) cinemaRoomBox).getScene().getWindow();
                stage.close();
            }

            for (CinemaRoom cinemaRoom : cinemaRooms) {
                cinemaRoomBox.getItems().add(cinemaRoom.getCinemaRoomName());
            }

            cinemaRoomBox.setValue(cinemaRoomBox.getItems().get(0));
        } catch (IOException e) {
            AdminPanel.showErrorModal("Непредвиденная ошибка", e.getMessage());
        }
    }

    public void closeModal(ActionEvent actionEvent) {
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        stage.close();
    }

    public void deleteCinemaRoom(ActionEvent actionEvent) {
        try {
            CinemaRoom chosenCinemaRoom = cinemaRooms.stream().filter(cinemaRoom -> cinemaRoom.getCinemaRoomName().equals(cinemaRoomBox.getValue())).findFirst().get();
            request.setRequestType(RequestType.DELETE_CINEMA_ROOM);
            request.setRequestMessage(gson.toJson(chosenCinemaRoom));

            out.println(gson.toJson(request));
            out.flush();

            String answer = in.readLine();
            response = gson.fromJson(answer, Response.class);

            if (response.getResponseStatus() == ResponseStatus.OK) {
                AdminPanel.showSuccessModal("Удаление кинозала", "Кинозал успешно удалён!");
                closeModal(actionEvent);
            }
        } catch (IOException e) {
            AdminPanel.showErrorModal("Непредвиденная ошибка", e.getMessage());
        }
    }
}
