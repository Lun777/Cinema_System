package com.example.cinemasystemclient.controllers;

import com.example.cinemasystemclient.enums.RequestType;
import com.example.cinemasystemclient.enums.ResponseStatus;
import com.example.cinemasystemclient.schemas.Movie;
import com.example.cinemasystemclient.schemas.Seance;
import com.example.cinemasystemclient.schemas.SeatReservation;
import com.example.cinemasystemclient.schemas.User;
import com.example.cinemasystemclient.utility.ClientSocket;
import com.example.cinemasystemclient.utility.Request;
import com.example.cinemasystemclient.utility.Response;
import com.example.cinemasystemclient.utility.adapters.LocalDateAdapter;
import com.example.cinemasystemclient.utility.adapters.LocalDateTimeAdapter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class SeanceInfo {
    @FXML
    private AnchorPane infoPane;
    @FXML
    private Label roomName;
    @FXML
    private Label time;
    @FXML
    private Label price;

    private User user;
    private Seance seance;
    private Movie movie;

    public void setUser(User user) {
        this.user = user;
    }

    public User getUser() {
        return user;
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
    }

    public void setSeanceData(Seance seance) {
        this.seance = seance;
        roomName.setText(roomName.getText() + seance.getCinemaRoom().getCinemaRoomName());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        time.setText(seance.getStartTime().format(formatter) + " - " + seance.getEndTime().format(formatter));
        price.setText(price.getText() + String.valueOf(seance.getPrice()));
    }

    public Seance getSeance() {
        return seance;
    }

    public void getCinemaRoomPage(MouseEvent mouseEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/cinema-hall.fxml"));
            Parent root = loader.load();
            CinemaHall controller = loader.getController();
            controller.setUser(user);
            controller.setCinemaRoom(seance.getCinemaRoom());
            controller.setSeance(seance);
            controller.setMovie(movie);

            Gson gson = new GsonBuilder()
                    .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                    .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                    .create();
            Request request = new Request();
            request.setRequestMessage(gson.toJson(seance));
            request.setRequestType(RequestType.GET_SEANCE_USER_RESERVATION);
            ClientSocket.getInstance().getOut().println(gson.toJson(request));
            ClientSocket.getInstance().getOut().flush();

            String answer = ClientSocket.getInstance().getIn().readLine();
            Response response = gson.fromJson(answer, Response.class);

            if (response.getResponseStatus() == ResponseStatus.OK) {
                controller.setCurrReservations(gson.fromJson(response.getResponseMessage(), new TypeToken<List<SeatReservation>>(){}.getType()));
            } else if (response.getResponseStatus() == ResponseStatus.ERROR) {
                System.out.println("Не удалось найти бронь");
                //Обработать ошибку
            }

            controller.initializeSeats();

            Stage stage = new Stage();
            stage.setResizable(false);
            stage.setTitle("Кинозал: " + seance.getCinemaRoom().getCinemaRoomName());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.setResizable(false);

            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
