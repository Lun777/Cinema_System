package com.example.cinemasystemclient.controllers.CRUD;

import com.example.cinemasystemclient.controllers.AdminPanel;
import com.example.cinemasystemclient.enums.RequestType;
import com.example.cinemasystemclient.enums.ResponseStatus;
import com.example.cinemasystemclient.schemas.Genre;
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
import java.util.ArrayList;
import java.util.List;

public class EditGenre {
    @FXML
    private ComboBox genreBox;
    @FXML
    private TextField genreNameField;
    @FXML
    private Button cancelButton;
    @FXML
    private Button saveButton;

    private Gson gson;
    private Request request;
    private Response response;
    private BufferedReader in;
    private PrintWriter out;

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
                AdminPanel.showErrorModal("Невозможность обновления объекта", "Список жанров пуст");
                Stage stage = (Stage) ((Node) genreBox).getScene().getWindow();
                stage.close();
            }

            for (Genre genre : genres) {
                genreBox.getItems().add(genre.getGenreName());
            }

            genreBox.setValue(genreBox.getItems().get(0));
            System.out.println(genreBox.getValue());
            changeGenreInfo(new ActionEvent());

        } catch (IOException e) {
            AdminPanel.showErrorModal("Непредвиденная ошибка", e.getMessage());
        }
    }

    public void changeGenreInfo(ActionEvent actionEvent) {
        Genre chosenGenre = genres.stream().filter(genre -> genre.getGenreName().equals(genreBox.getValue())).findFirst().get();
        genreNameField.setText(chosenGenre.getGenreName());
    }

    public void closeModal(ActionEvent actionEvent) {
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        stage.close();
    }

    public void editGenre(ActionEvent actionEvent) {
        if (genreNameField.getText().isEmpty()) {
            AdminPanel.showErrorModal("Пустое поле", "Все поля должны быть заполнены!");
            return;
        }

        Genre chosenGenre = genres.stream().filter(genre -> genre.getGenreName().equals(genreBox.getValue())).findFirst().get();

        Genre genre = new Genre();
        genre.setId(chosenGenre.getId());
        genre.setGenreName(genreNameField.getText());

        try {
            Gson gson = new GsonBuilder()
                    .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                    .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                    .create();
            Request request = new Request();
            request.setRequestMessage(gson.toJson(genre));
            request.setRequestType(RequestType.UPDATE_GENRE);
            ClientSocket.getInstance().getOut().println(gson.toJson(request));
            ClientSocket.getInstance().getOut().flush();

            String answer = ClientSocket.getInstance().getIn().readLine();
            Response response = gson.fromJson(answer, Response.class);

            if (response.getResponseStatus() == ResponseStatus.UNIQUE_RESULT_ERROR) {
                AdminPanel.showErrorModal("Ошибка уникальности", "Жанр с таким названием уже существует");
                return;
            }
            if (response.getResponseStatus() == ResponseStatus.ERROR) {
                AdminPanel.showErrorModal("Ошибка сервера", response.getResponseMessage());
                return;
            }
            if (response.getResponseStatus() == ResponseStatus.OK) {
                AdminPanel.showSuccessModal("Изменение жанра", "Жанр успешно изменён!");
                closeModal(actionEvent);
            }
        } catch (IOException e) {
            AdminPanel.showErrorModal("Непредвиденная ошибка", e.getMessage());
        }
    }

}
