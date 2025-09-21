package com.example.cinemasystemclient.controllers;

import com.example.cinemasystemclient.enums.RequestType;
import com.example.cinemasystemclient.enums.ResponseStatus;
import com.example.cinemasystemclient.schemas.User;
import com.example.cinemasystemclient.schemas.Poster;
import com.example.cinemasystemclient.utility.ClientSocket;
import com.example.cinemasystemclient.utility.Request;
import com.example.cinemasystemclient.utility.Response;
import com.example.cinemasystemclient.utility.adapters.LocalDateAdapter;
import com.example.cinemasystemclient.utility.adapters.LocalDateTimeAdapter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class Posters {
    @FXML
    private Button titleSortButton;
    @FXML
    private Button ratingSortButton;
    @FXML
    private ToggleButton sortOrder;
    @FXML
    private Slider ratingSlider;
    private int sliderValue;
    @FXML
    private ChoiceBox genreBox;
    @FXML
    private ChoiceBox directorBox;
    @FXML
    private VBox postersList;
    @FXML
    private BorderPane root;

    private Label noPosters;

    private Header headerController;
    private User user;
    private List<Poster> posters;
    private List<Poster> currentPosters;
    private Set<String> genres;
    private Set<String> directors;
    private Gson gson;
    private Request request;
    private Response response;
    private BufferedReader in;
    private PrintWriter out;
    private FXMLLoader loader;
    private PosterPage posterPageController;
    
    @FXML
    public void initialize() {
        loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/header.fxml"));
        try {
            Node headerNode = loader.load();
            headerController = loader.getController();
            root.setTop(headerNode);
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

            if (response.getResponseStatus() == ResponseStatus.OK) {
                Type posterListType = new TypeToken<List<com.example.cinemasystemclient.schemas.Poster>>() {}.getType();
                posters = gson.fromJson(response.getResponseMessage(), posterListType);
                genres = new HashSet<>();
                directors = new HashSet<>();
                for (Poster poster : posters) {
                    genres.add(poster.getMovie().getGenre().getGenreName());
                    directors.add(poster.getMovie().getDirector());
                }
                currentPosters = new ArrayList<>(posters);
                int index = changeListPosters(currentPosters);
                if (index == 1) {
                    addNoPostersLabel();
                }
                EventHandler<ActionEvent> handler = genreBox.getOnAction();
                genreBox.setOnAction(null);
                directorBox.setOnAction(null);
                ObservableList<String> genresList = FXCollections.observableArrayList("Все");
                for (String genre : genres) {
                    genresList.add(genre);
                }
                genreBox.setItems(genresList);
                genreBox.setValue("Все");
                ObservableList<String> directorsList = FXCollections.observableArrayList("Все");
                for (String director : directors) {
                    directorsList.add(director);
                }
                directorBox.setItems(directorsList);
                directorBox.setValue("Все");

                genreBox.setOnAction(handler);
                directorBox.setOnAction(handler);



                ratingSlider.setMin(posters.stream().mapToInt(Poster::getDiff).min().orElseThrow());
                ratingSlider.setMax(posters.stream().mapToInt(Poster::getDiff).max().orElseThrow());
                ratingSlider.setShowTickLabels(true);
                ratingSlider.setValue(ratingSlider.getMin());
                ratingSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
                    sliderValue = newValue.intValue();
                    filter(new ActionEvent());
                });
            }
            if (response.getResponseStatus() == ResponseStatus.ERROR) {
                addNoPostersLabel();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void setUser(User user) {
        this.user = user;
        headerController.setUser(user);
    }
    public User getUser() {
        return user;
    }

    public int changeListPosters(List<Poster> posters) {
        int index = 1;
        for (Poster poster : posters) {
            loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/poster.fxml"));
            try {
                Node posterNode = loader.load();
                PosterController controller = loader.getController();
                controller.setPosterData(poster, index);
                posterNode.setId(poster.getMovie().getTitle());
                posterNode.setOnMouseClicked(event -> {
                    try {
                        loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/poster-page.fxml"));
                        Parent root = loader.load();
                        posterPageController = loader.getController();
                        posterPageController.setUser(user);
                        posterPageController.setPosterData(poster);
                        Stage stage = (Stage) genreBox.getScene().getWindow();
                        Scene newScene = new Scene(root);
                        stage.setScene(newScene);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                });
                postersList.getChildren().add(posterNode);
                index++;
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return index;
    }
    
    public void addNoPostersLabel() {
        noPosters = new Label("Нет доступных афиш");
        noPosters.setFont(new Font(24));
        noPosters.setAlignment(Pos.BASELINE_CENTER);
        noPosters.setPrefWidth(700);
        postersList.getChildren().add(noPosters);
    }


    public void sortByTitle(ActionEvent actionEvent) {
        if (sortOrder.isSelected()) {
            currentPosters.sort(Comparator.comparing(poster -> poster.getMovie().getTitle(), Comparator.reverseOrder()));
        } else {
            currentPosters.sort(Comparator.comparing(poster -> poster.getMovie().getTitle()));
        }
        titleSortButton.setDisable(true);
        ratingSortButton.setDisable(false);

        postersList.getChildren().clear();

        int index = changeListPosters(currentPosters);

        if (index == 1) {
            addNoPostersLabel();
        }
    }

    public void sortByRating(ActionEvent actionEvent) {
        if (sortOrder.isSelected()) {
            currentPosters.sort(Comparator.comparingInt(Poster::getDiff).reversed());
        } else {
            currentPosters.sort(Comparator.comparingInt(Poster::getDiff));
        }
        ratingSortButton.setDisable(true);
        titleSortButton.setDisable(false);

        postersList.getChildren().clear();

        int index = changeListPosters(currentPosters);

        if (index == 1) {
            addNoPostersLabel();
        }
    }

    public void changeOrder(ActionEvent actionEvent) {
        postersList.getChildren().clear();

        Collections.reverse(currentPosters);

        changeListPosters(currentPosters);
    }

    public void filter(ActionEvent actionEvent) {
        if (posters.isEmpty()) {
            return;
        }

        currentPosters = new ArrayList<>(posters);

        if (!genreBox.getValue().equals("Все")) {
            currentPosters = currentPosters.stream().filter(poster -> poster.getMovie().getGenre().getGenreName().equals(genreBox.getValue())).collect(Collectors.toList());
        }

        if (!directorBox.getValue().equals("Все")) {
            currentPosters = currentPosters.stream().filter(poster -> poster.getMovie().getDirector().equals(directorBox.getValue())).collect(Collectors.toList());
        }

        if (ratingSlider.getValue() != ratingSlider.getMin()) {
            currentPosters = currentPosters.stream().filter(poster -> poster.getDiff() >= sliderValue).collect(Collectors.toList());
        }

        if (titleSortButton.isDisable()) {
            sortByTitle(actionEvent);
        } else if (ratingSortButton.isDisable()) {
            sortByRating(actionEvent);
        } else {
            postersList.getChildren().clear();

            int index = changeListPosters(currentPosters);

            if (index == 1) {
                addNoPostersLabel();
            }
        }
    }
}
