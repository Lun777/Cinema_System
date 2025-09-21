package com.example.cinemasystemclient.controllers.CRUD;

import com.example.cinemasystemclient.controllers.AdminPanel;
import com.example.cinemasystemclient.enums.RequestType;
import com.example.cinemasystemclient.enums.ResponseStatus;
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
import java.util.ArrayList;
import java.util.List;

public class EditPoster {
    @FXML
    private ComboBox posterBox;
    @FXML
    private TextField posterURLField;
    @FXML
    private TextArea posterDescriptionArea;
    @FXML
    private ComboBox movieBox;
    @FXML
    private Button cancelButton;
    @FXML
    private Button saveButton;

    private Gson gson;
    private Request request;
    private Response response;
    private BufferedReader in;
    private PrintWriter out;

    List<Poster> posters = new ArrayList<>();
    List<Movie> movies = new ArrayList<>();

    Poster chosenPoster;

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
            request.setRequestType(RequestType.GET_ALL_POSTERS);
            request.setRequestMessage("");
            out.println(gson.toJson(request));
            out.flush();

            String answer = in.readLine();
            response = gson.fromJson(answer, Response.class);

            if (response.getResponseStatus() == ResponseStatus.ERROR) {
                AdminPanel.showErrorModal("Ошибка сервера", response.getResponseMessage());
                return;
            }

            Type PosterListType = new TypeToken<List<Poster>>() {}.getType();

            posters = gson.fromJson(response.getResponseMessage(), PosterListType);

            if (posters.isEmpty()) {
                AdminPanel.showErrorModal("Невозможность обновления объекта", "Список афиш пуст");
                Stage stage = (Stage) ((Node) posterBox).getScene().getWindow();
                stage.close();
            }

            for (Poster poster : posters) {
                posterBox.getItems().add(poster.getMovie().getTitle());
            }

            request.setRequestType(RequestType.GET_FREE_MOVIES);
            request.setRequestMessage("");
            out.println(gson.toJson(request));
            out.flush();

            answer = in.readLine();
            response = gson.fromJson(answer, Response.class);

            if (response.getResponseStatus() == ResponseStatus.ERROR) {
                AdminPanel.showErrorModal("Ошибка сервера", response.getResponseMessage());
                return;
            }

            Type MovieListType = new TypeToken<List<Movie>>() {}.getType();

            movies = gson.fromJson(response.getResponseMessage(), MovieListType);

            for (Movie movie : movies) {
                movieBox.getItems().add(movie.getTitle());
            }

            posterBox.setValue(posterBox.getItems().get(0));
            changePosterInfo(new ActionEvent());
        } catch (IOException e) {
            AdminPanel.showErrorModal("Непредвиденная ошибка", e.getMessage());
        }
    }

    public void changePosterInfo(ActionEvent actionEvent) {
        if (chosenPoster != null) {
            movieBox.getItems().remove(chosenPoster.getMovie().getTitle());
            movies.remove(chosenPoster.getMovie());
        }
        chosenPoster = posters.stream().filter(poster -> poster.getMovie().getTitle().equals(posterBox.getValue())).findFirst().get();
        posterURLField.setText(chosenPoster.getPosterURL());
        posterDescriptionArea.setText(chosenPoster.getDescription());
        movieBox.getItems().add(chosenPoster.getMovie().getTitle());
        movieBox.setValue(chosenPoster.getMovie().getTitle());
        movies.add(chosenPoster.getMovie());
    }

    public void closeModal(ActionEvent actionEvent) {
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        stage.close();
    }

    public void editPoster(ActionEvent actionEvent) {
        if (posterURLField.getText().isEmpty() || posterDescriptionArea.getText().isEmpty()) {
            AdminPanel.showErrorModal("Пустое поле", "Все поля должны быть заполнены!");
            return;
        }

        chosenPoster = posters.stream().filter(poster -> poster.getMovie().getTitle().equals(posterBox.getValue())).findFirst().get();

        Poster poster = new Poster();
        poster.setId(chosenPoster.getId());
        poster.setPosterURL(posterURLField.getText());
        poster.setDescription(posterDescriptionArea.getText());
        poster.setLikes(0);
        poster.setDislikes(0);
        poster.setMovie(movies.stream().filter(movie -> movie.getTitle().equals(movieBox.getValue().toString())).findFirst().get());

        try {
            request.setRequestType(RequestType.UPDATE_POSTER);
            request.setRequestMessage(gson.toJson(poster));
            out.println(gson.toJson(request));
            out.flush();

            String answer = in.readLine();
            response = gson.fromJson(answer, Response.class);

            if (response.getResponseStatus() == ResponseStatus.BAD_ICON) {
                AdminPanel.showErrorModal("Неправильная ссылка", "Нерабочая ссылка или неправильный формат (Поддерживаемые форматы: .jp(e)g, .png");
                return;
            }
            if (response.getResponseStatus() == ResponseStatus.ERROR) {
                AdminPanel.showErrorModal("Ошибка сервера", response.getResponseMessage());
                return;
            }
            if (response.getResponseStatus() == ResponseStatus.OK) {
                AdminPanel.showSuccessModal("Изменение афиши", "Афиша успешно обновлена!");
                closeModal(actionEvent);
            }
        } catch (IOException e) {
            AdminPanel.showErrorModal("Непредвиденная ошибка", e.getMessage());
        }
    }
}
