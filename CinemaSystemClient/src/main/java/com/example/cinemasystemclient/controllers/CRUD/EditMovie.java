package com.example.cinemasystemclient.controllers.CRUD;

import com.example.cinemasystemclient.controllers.AdminPanel;
import com.example.cinemasystemclient.enums.RequestType;
import com.example.cinemasystemclient.enums.ResponseStatus;
import com.example.cinemasystemclient.schemas.Genre;
import com.example.cinemasystemclient.schemas.Movie;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class EditMovie {
    @FXML
    private ComboBox movieBox;
    @FXML
    private TextField movieNameField;
    @FXML
    private ComboBox hoursBox;
    @FXML
    private ComboBox minutesBox;
    @FXML
    private ComboBox yearsBox;
    @FXML
    private ComboBox monthsBox;
    @FXML
    private ComboBox daysBox;
    @FXML
    private TextField directorField;
    @FXML
    private ComboBox genreBox;
    @FXML
    private Button cancelButton;
    @FXML
    private Button saveButton;

    private Gson gson;
    private Request request;
    private Response response;
    private BufferedReader in;
    private PrintWriter out;

    List<Movie> movies = new ArrayList<>();
    List<Genre> genres = new ArrayList<>();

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
                AdminPanel.showErrorModal("Невозможность обновления объекта", "Список фильмов пуст");
                Stage stage = (Stage) ((Node) movieBox).getScene().getWindow();
                stage.close();
            }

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

            for (Movie movie : movies) {
                movieBox.getItems().add(movie.getTitle());
            }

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

            answer = in.readLine();
            response = gson.fromJson(answer, Response.class);

            if (response.getResponseStatus() == ResponseStatus.ERROR) {
                AdminPanel.showErrorModal("Ошибка сервера", response.getResponseMessage());
                return;
            }

            Type GenreListType = new TypeToken<List<Genre>>() {}.getType();

            genres = gson.fromJson(response.getResponseMessage(), GenreListType);

            for (Genre genre : genres) {
                genreBox.getItems().add(genre.getGenreName());
            }

            movieBox.setValue(movieBox.getItems().get(0));

            changeMovieInfo(new ActionEvent());
        } catch (IOException e) {
            AdminPanel.showErrorModal("Непредвиденная ошибка", e.getMessage());
        }
    }

    public void changeMovieInfo(ActionEvent actionEvent) {
        Movie chosenMovie = movies.stream().filter(movie -> movie.getTitle().equals(movieBox.getValue())).findFirst().get();
        movieNameField.setText(chosenMovie.getTitle());
        directorField.setText(chosenMovie.getDirector());
        genreBox.setValue(chosenMovie.getGenre().getGenreName());
        hoursBox.setValue(String.valueOf((chosenMovie.getDuration() / 60)));
        minutesBox.setValue(String.valueOf((chosenMovie.getDuration() % 60)));
        yearsBox.setValue(String.valueOf(chosenMovie.getReleaseDate().getYear()));
        monthsBox.setValue(String.valueOf(chosenMovie.getReleaseDate().getMonth()));
        getDays(new ActionEvent());
        daysBox.setValue(String.valueOf(chosenMovie.getReleaseDate().getDayOfMonth()));
    }

    public void getDays(ActionEvent actionEvent) {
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

    public void editMovie(ActionEvent actionEvent) {
        if (movieNameField.getText().isEmpty() || directorField.getText().isEmpty()) {
            AdminPanel.showErrorModal("Пустое поле", "Все поля должны быть заполнены!");
            return;
        }

        Movie chosenMovie = movies.stream().filter(movie -> movie.getTitle().equals(movieBox.getValue())).findFirst().get();

        Movie movie = new Movie();
        movie.setId(chosenMovie.getId());
        movie.setTitle(movieNameField.getText());
        movie.setDirector(directorField.getText());
        movie.setDuration(Integer.parseInt(hoursBox.getValue().toString()) * 60 + Integer.parseInt(minutesBox.getValue().toString()));
        movie.setReleaseDate(LocalDate.of(Integer.parseInt(yearsBox.getValue().toString()), Month.valueOf(monthsBox.getValue().toString()), Integer.parseInt(daysBox.getValue().toString())));
        movie.setGenre(genres.stream().filter(genre -> genre.getGenreName().equals(genreBox.getValue().toString())).findFirst().get());

        try {
            request.setRequestType(RequestType.UPDATE_MOVIE);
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
                AdminPanel.showSuccessModal("Изменение фильма", "Фильм успешно изменён!");
                closeModal(actionEvent);
            }
        } catch (IOException e) {
            AdminPanel.showErrorModal("Непредвиденная ошибка", e.getMessage());
        }
    }
}
