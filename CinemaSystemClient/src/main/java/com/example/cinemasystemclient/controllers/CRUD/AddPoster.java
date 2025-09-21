package com.example.cinemasystemclient.controllers.CRUD;

import com.example.cinemasystemclient.controllers.AdminPanel;
import com.example.cinemasystemclient.enums.RequestType;
import com.example.cinemasystemclient.enums.ResponseStatus;
import com.example.cinemasystemclient.schemas.Genre;
import com.example.cinemasystemclient.schemas.Movie;
import com.example.cinemasystemclient.schemas.Poster;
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
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;

public class AddPoster {
    @FXML
    private TextField posterURLField;
    @FXML
    private TextArea posterDescriptionArea;
    @FXML
    private ComboBox movieBox;
    @FXML
    private Button cancelButton;
    @FXML
    private Button addButton;

    private Gson gson;
    private Request request;
    private Response response;
    private BufferedReader in;
    private PrintWriter out;

    private List<Movie> movies = new ArrayList<>();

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
            request.setRequestType(RequestType.GET_FREE_MOVIES);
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
                AdminPanel.showErrorModal("Невозможность создания объекта", "У фильма должна быть уникальная афиша, сперва создайте фильм для продолжения действия");
                Stage stage = (Stage) ((Node) movieBox).getScene().getWindow();
                stage.close();
            }

            for (Movie movie : movies) {
                movieBox.getItems().add(movie.getTitle());
            }

            movieBox.setValue(movieBox.getItems().get(0));
        } catch (IOException e) {
            AdminPanel.showErrorModal("Непредвиденная ошибка", e.getMessage());
        }
    }

    public void closeModal(ActionEvent actionEvent) {
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        stage.close();
    }

    public void addPoster(ActionEvent actionEvent) {
        if (posterURLField.getText().isEmpty() || posterDescriptionArea.getText().isEmpty()) {
            AdminPanel.showErrorModal("Пустое поле", "Все поля должны быть заполнены!");
            return;
        }

        Poster poster = new Poster();
        poster.setPosterURL(posterURLField.getText());
        poster.setDescription(posterDescriptionArea.getText());
        poster.setLikes(0);
        poster.setDislikes(0);
        poster.setMovie(movies.stream().filter(movie -> movie.getTitle().equals(movieBox.getValue().toString())).findFirst().get());

        try {
            request.setRequestType(RequestType.ADD_POSTER);
            request.setRequestMessage(gson.toJson(poster));
            out.println(gson.toJson(request));
            out.flush();

            String answer = in.readLine();
            response = gson.fromJson(answer, Response.class);

            if (response.getResponseStatus() == ResponseStatus.BAD_ICON) {
                AdminPanel.showErrorModal("Неправильная ссылка", response.getResponseMessage());
                return;
            }
            if (response.getResponseStatus() == ResponseStatus.ERROR) {
                AdminPanel.showErrorModal("Ошибка сервера", response.getResponseMessage());
                return;
            }
            if (response.getResponseStatus() == ResponseStatus.OK) {
                AdminPanel.showSuccessModal("Добавление афиши", "Афиша успешно добавлен!");
                closeModal(actionEvent);
            }
        } catch (IOException e) {
            AdminPanel.showErrorModal("Непредвиденная ошибка", e.getMessage());
        }
    }
}
