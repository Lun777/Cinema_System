package com.example.cinemasystemclient.controllers.CRUD;

import com.example.cinemasystemclient.controllers.AdminPanel;
import com.example.cinemasystemclient.enums.RequestType;
import com.example.cinemasystemclient.enums.ResponseStatus;
import com.example.cinemasystemclient.schemas.CinemaRoom;
import com.example.cinemasystemclient.schemas.Movie;
import com.example.cinemasystemclient.schemas.Seance;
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
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Type;
import java.time.*;
import java.util.ArrayList;
import java.util.List;

public class AddSession {
    @FXML
    private ComboBox beginYearsBox;
    @FXML
    private ComboBox beginMonthsBox;
    @FXML
    private ComboBox beginDaysBox;
    @FXML
    private ComboBox beginHoursBox;
    @FXML
    private ComboBox beginMinutesBox;
    @FXML
    private ComboBox endYearsBox;
    @FXML
    private ComboBox endMonthsBox;
    @FXML
    private ComboBox endDaysBox;
    @FXML
    private ComboBox endHoursBox;
    @FXML
    private ComboBox endMinutesBox;
    @FXML
    private TextField priceField;
    @FXML
    private ComboBox movieBox;
    @FXML
    private ComboBox cinemaRoomBox;
    @FXML
    private Button cancelButton;
    @FXML
    private Button addButton;

    private Gson gson;
    private Request request;
    private Response response;
    private BufferedReader in;
    private PrintWriter out;

    List<Movie> movies = new ArrayList<>();
    List<CinemaRoom> cinemaRooms = new ArrayList<>();

    @FXML
    public void initialize() {
        for (int i = 0; i <= 24; i++) {
            beginHoursBox.getItems().add(String.valueOf(i));
            endHoursBox.getItems().add(String.valueOf(i));
        }
        for (int i = 0; i <= 60; i++) {
            beginMinutesBox.getItems().add(String.valueOf(i));
            endMinutesBox.getItems().add(String.valueOf(i));
        }
        int year = LocalDate.now().getYear();
        beginYearsBox.getItems().add(String.valueOf(year));
        beginYearsBox.getItems().add(String.valueOf(year + 1));
        endYearsBox.getItems().add(String.valueOf(year));
        endYearsBox.getItems().add(String.valueOf(year + 1));
        for (int i = 1; i <= 12; i++) {
            beginMonthsBox.getItems().add(Month.of(i).name());
            endMonthsBox.getItems().add(Month.of(i).name());
        }

        beginHoursBox.setValue(beginHoursBox.getItems().get(2));
        endHoursBox.setValue(endHoursBox.getItems().get(2));
        beginMinutesBox.setValue(beginMinutesBox.getItems().get(30));
        endMinutesBox.setValue(endMinutesBox.getItems().get(30));
        beginYearsBox.setValue(beginYearsBox.getItems().get(0));
        endYearsBox.setValue(endYearsBox.getItems().get(0));
        beginMonthsBox.setValue(beginMonthsBox.getItems().get(6));
        endMonthsBox.setValue(endMonthsBox.getItems().get(6));
        getBeginDays(new ActionEvent());
        getEndDays(new ActionEvent());

        try {
            gson = new GsonBuilder()
                    .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                    .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                    .create();
            request = new Request();
            response = new Response();
            in = ClientSocket.getInstance().getIn();
            out = ClientSocket.getInstance().getOut();
            request.setRequestType(RequestType.GET_ALL_MOVIES);
            request.setRequestMessage("");
            out.println(gson.toJson(request));
            out.flush();

            String answer = in.readLine();
            response = gson.fromJson(answer, Response.class);

            if (response.getResponseStatus() == ResponseStatus.ERROR) {
                AdminPanel.showErrorModal("Ошибка сервера", response.getResponseMessage());
                return;
            }

            Type MovieListType = new TypeToken<List<Movie>>() {}.getType();

            movies = gson.fromJson(response.getResponseMessage(), MovieListType);

            if (movies.isEmpty()) {
                AdminPanel.showErrorModal("Невозможность создания объекта", "У вас нет ни одного фильма, сперва создайте фильм для продолжения действия");
                Stage stage = (Stage) ((Node) movieBox).getScene().getWindow();
                stage.close();
            }

            for (Movie movie : movies) {
                movieBox.getItems().add(movie.getTitle());
            }

            request.setRequestType(RequestType.GET_ALL_CINEMA_ROOMS);
            request.setRequestMessage("");
            out.println(gson.toJson(request));
            out.flush();

            answer = in.readLine();
            response = gson.fromJson(answer, Response.class);

            if (response.getResponseStatus() == ResponseStatus.ERROR) {
                AdminPanel.showErrorModal("Ошибка сервера", response.getResponseMessage());
                return;
            }

            Type CinemaRoomListType = new TypeToken<List<CinemaRoom>>() {}.getType();

            cinemaRooms = gson.fromJson(response.getResponseMessage(), CinemaRoomListType);

            if (cinemaRooms.isEmpty()) {
                AdminPanel.showErrorModal("Невозможность создания объекта", "У вас нет ни одного кинозала, сперва создайте кинозал для продолжения действия");
                Stage stage = (Stage) ((Node) movieBox).getScene().getWindow();
                stage.close();
            }

            for (CinemaRoom cinemaRoom : cinemaRooms) {
                cinemaRoomBox.getItems().add(cinemaRoom.getCinemaRoomName());
            }

            movieBox.setValue(movieBox.getItems().get(0));
            cinemaRoomBox.setValue(cinemaRoomBox.getItems().get(0));
        } catch (IOException e) {
            AdminPanel.showErrorModal("Непредвиденная ошибка", e.getMessage());
            return;
        }
    }

    public void getBeginDays(ActionEvent event) {
        if (beginMonthsBox.getValue() != null && beginYearsBox.getValue() != null) {
            beginDaysBox.getItems().clear();
            int daysCount = YearMonth.of(Integer.parseInt(beginYearsBox.getValue().toString()), Month.valueOf(beginMonthsBox.getValue().toString())).lengthOfMonth();
            for (int i = 1; i <= daysCount; i++) {
                beginDaysBox.getItems().add(String.valueOf(i));
            }
            beginDaysBox.setValue(beginDaysBox.getItems().get(0));
        }
    }

    public void getEndDays(ActionEvent event) {
        if (endMonthsBox.getValue() != null && endYearsBox.getValue() != null) {
            endDaysBox.getItems().clear();
            int daysCount = YearMonth.of(Integer.parseInt(endYearsBox.getValue().toString()), Month.valueOf(endMonthsBox.getValue().toString())).lengthOfMonth();
            for (int i = 1; i <= daysCount; i++) {
                endDaysBox.getItems().add(String.valueOf(i));
            }
            endDaysBox.setValue(endDaysBox.getItems().get(0));
        }
    }

    public void closeModal(ActionEvent actionEvent) {
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        stage.close();
    }

    public void addSession(ActionEvent actionEvent) {
        if (priceField.getText().isEmpty()) {
            AdminPanel.showErrorModal("Пустое поле", "Все поля должны быть заполнены!");
            return;
        }

        double roundedPrice;
        String priceText = priceField.getText();
        try {
            double price = Double.parseDouble(priceText);
            roundedPrice = Math.round(price * 100) / 100.0;
        } catch (NumberFormatException e) {
            AdminPanel.showErrorModal("Неправильный формат числа", "Цена должна записываться через точку");
            return;
        }

        Seance seance = new Seance();
        seance.setPrice(roundedPrice);
        seance.setStartTime(LocalDateTime.of(Integer.parseInt(beginYearsBox.getValue().toString()),
                Month.valueOf(beginMonthsBox.getValue().toString()),
                Integer.parseInt(beginDaysBox.getValue().toString()),
                Integer.parseInt(beginHoursBox.getValue().toString()),
                Integer.parseInt(beginMinutesBox.getValue().toString())
        ));
        seance.setEndTime(LocalDateTime.of(Integer.parseInt(endYearsBox.getValue().toString()),
                Month.valueOf(endMonthsBox.getValue().toString()),
                Integer.parseInt(endDaysBox.getValue().toString()),
                Integer.parseInt(endHoursBox.getValue().toString()),
                Integer.parseInt(endMinutesBox.getValue().toString())
        ));

        if (seance.getStartTime().isAfter(seance.getEndTime()) || seance.getStartTime().equals(seance.getEndTime())) {
            AdminPanel.showErrorModal("Неправильное время", "Время конца сеанса должно быть позднее начала");
            return;
        }
        seance.setMovie(movies.stream().filter(movie -> movie.getTitle().equals(movieBox.getValue().toString())).findFirst().get());
        seance.setCinemaRoom(cinemaRooms.stream().filter(room -> room.getCinemaRoomName().equals(cinemaRoomBox.getValue().toString())).findFirst().get());

        try {
            request.setRequestType(RequestType.ADD_SEANCE);
            request.setRequestMessage(gson.toJson(seance));
            out.println(gson.toJson(request));
            out.flush();

            String answer = in.readLine();
            response = gson.fromJson(answer, Response.class);

            if (response.getResponseStatus() == ResponseStatus.BAD_TIME) {
                AdminPanel.showErrorModal("Наложение расписания", "В данный промежуток времени в этом кинозале уже запланирован сеанс");
                return;
            }

            if (response.getResponseStatus() == ResponseStatus.BAD_DATE) {
                AdminPanel.showErrorModal("Прошедшее время", "Нельзя поставить сеанс в прошлом");
            }

            if (response.getResponseStatus() == ResponseStatus.ERROR) {
                AdminPanel.showErrorModal("Ошибка сервера", response.getResponseMessage());
                return;
            }
            if (response.getResponseStatus() == ResponseStatus.OK) {
                AdminPanel.showSuccessModal("Добавление сеанса", "Сеанс успешно добавлен!");
                closeModal(actionEvent);
            }
        } catch (IOException e) {
            AdminPanel.showErrorModal("Непредвиденная ошибка", e.getMessage());
        }
    }
}
