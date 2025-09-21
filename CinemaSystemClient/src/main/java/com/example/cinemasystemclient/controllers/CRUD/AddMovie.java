package com.example.cinemasystemclient.controllers.CRUD;

import com.example.cinemasystemclient.controllers.AdminPanel;
import com.example.cinemasystemclient.enums.RequestType;
import com.example.cinemasystemclient.enums.ResponseStatus;
import com.example.cinemasystemclient.schemas.CinemaRoom;
import com.example.cinemasystemclient.schemas.Genre;
import com.example.cinemasystemclient.schemas.Movie;
import com.example.cinemasystemclient.schemas.SeatReservation;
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
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class AddMovie {
    @FXML
    public TextField filmNameField;
    @FXML
    public ComboBox hoursBox;
    @FXML
    public ComboBox minutesBox;
    @FXML
    public ComboBox yearsBox;
    @FXML
    public ComboBox monthsBox;
    @FXML
    public ComboBox daysBox;
    @FXML
    public TextField directorField;
    @FXML
    public ComboBox genresBox;
    @FXML
    public Button cancelButton;
    @FXML
    public Button addButton;

    private Gson gson;
    private Request request;
    private Response response;
    private BufferedReader in;
    private PrintWriter out;

    List<Genre> genres = new ArrayList<>();

    @FXML
    public void initialize() {
        for (int i = 0; i <= 12; i++) {
            hoursBox.getItems().add(String.valueOf(i));
        }
        for (int i = 0; i < 60; i++) {
            minutesBox.getItems().add(String.valueOf(i));
        }
        for (int i = 1900; i <= 2030; i++) {
            yearsBox.getItems().add(String.valueOf(i));
        }
        for (int i = 1; i <= 12; i++) {
            monthsBox.getItems().add(Month.of(i).name());
        }

        hoursBox.setValue(hoursBox.getItems().get(2));
        minutesBox.setValue(minutesBox.getItems().get(30));
        yearsBox.setValue(yearsBox.getItems().get(100));
        monthsBox.setValue(monthsBox.getItems().get(6));
        getDays(new ActionEvent());

        try {
            gson = new GsonBuilder()
                    .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                    .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                    .create();
            request = new Request();
            response = new Response();
            in = ClientSocket.getInstance().getIn();
            out = ClientSocket.getInstance().getOut();
            request.setRequestType(RequestType.GET_ALL_GENRES);
            request.setRequestMessage("");
            out.println(gson.toJson(request));
            out.flush();

            String answer = in.readLine();
            response = gson.fromJson(answer, Response.class);

            if (response.getResponseStatus() == ResponseStatus.ERROR) {
                AdminPanel.showErrorModal("Ошибка сервера", response.getResponseMessage());
                return;
            }

            Type GenreListType = new TypeToken<List<Genre>>() {}.getType();

            genres = gson.fromJson(response.getResponseMessage(), GenreListType);

            if (genres.isEmpty()) {
                AdminPanel.showErrorModal("Невозможность создания объекта", "У вас нет ни одного жанра, сперва создайте жанр для продолжения действия");
                Stage stage = (Stage) ((Node) genresBox).getScene().getWindow();
                stage.close();
            }

            for (Genre genre : genres) {
                genresBox.getItems().add(genre.getGenreName());
            }

            genresBox.setValue(genresBox.getItems().get(0));
        } catch (IOException e) {
            AdminPanel.showErrorModal("Непредвиденная ошибка", e.getMessage());
        }
    }

    public void getDays(ActionEvent event) {
        if (monthsBox.getValue() != null && yearsBox.getValue() != null) {
            daysBox.getItems().clear();
            int daysCount = YearMonth.of(Integer.parseInt(yearsBox.getValue().toString()), Month.valueOf(monthsBox.getValue().toString())).lengthOfMonth();
            for (int i = 1; i <= daysCount; i++) {
                daysBox.getItems().add(String.valueOf(i));
            }
            daysBox.setValue(daysBox.getItems().get(0));
        }
    }

    public void closeModal(ActionEvent actionEvent) {
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        stage.close();
    }

    public void addMovie(ActionEvent actionEvent) {
        if (filmNameField.getText().isEmpty() || directorField.getText().isEmpty()) {
            AdminPanel.showErrorModal("Пустое поле", "Все поля должны быть заполнены!");
            return;
        }

        Movie movie = new Movie();
        movie.setTitle(filmNameField.getText());
        movie.setDirector(directorField.getText());
        movie.setDuration(Integer.parseInt(hoursBox.getValue().toString()) * 60 + Integer.parseInt(minutesBox.getValue().toString()));
        movie.setReleaseDate(LocalDate.of(Integer.parseInt(yearsBox.getValue().toString()), Month.valueOf(monthsBox.getValue().toString()), Integer.parseInt(daysBox.getValue().toString())));
        movie.setGenre(genres.stream().filter(genre -> genre.getGenreName().equals(genresBox.getValue().toString())).findFirst().get());

        try {
            request.setRequestType(RequestType.ADD_MOVIE);
            request.setRequestMessage(gson.toJson(movie));
            out.println(gson.toJson(request));
            out.flush();

            String answer = in.readLine();
            response = gson.fromJson(answer, Response.class);

            if (response.getResponseStatus() == ResponseStatus.UNIQUE_RESULT_ERROR) {
                AdminPanel.showErrorModal("Ошибка уникальности", "Фильм с таким названием уже существует");
                return;
            }
            if (response.getResponseStatus() == ResponseStatus.ERROR) {
                AdminPanel.showErrorModal("Ошибка сервера", response.getResponseMessage());
                return;
            }
            if (response.getResponseStatus() == ResponseStatus.OK) {
                AdminPanel.showSuccessModal("Добавление фильма", "Фильм успешно добавлен!");
                closeModal(actionEvent);
            }
        } catch (IOException e) {
            AdminPanel.showErrorModal("Непредвиденная ошибка", e.getMessage());
        }
    }
}
