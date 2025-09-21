package com.example.cinemasystemclient.controllers;

import com.example.cinemasystemclient.enums.RequestType;
import com.example.cinemasystemclient.enums.ResponseStatus;
import com.example.cinemasystemclient.schemas.Poster;
import com.example.cinemasystemclient.schemas.Seance;
import com.example.cinemasystemclient.schemas.User;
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
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class Schedule {
    @FXML
    private ChoiceBox dayBox;
    @FXML
    private VBox seancesList;
    @FXML
    private Label currDaySeances;
    @FXML
    private BorderPane root;

    private Gson gson;
    private Request request;
    private Response response;
    private BufferedReader in;
    private PrintWriter out;
    private FXMLLoader loader;

    private Header headerController;
    private User user;
    private List<Poster> movieCards;
    private Set<LocalDate> seancesDate;
    private LocalDate currDate;

    @FXML
    public void initialize() {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/header.fxml"));
        try {
            Node headerNode = loader.load();
            headerController = loader.getController();
            root.setTop(headerNode);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void setUser(User user) {
        this.user = user;
        headerController.setUser(user);
        setPageData();
    }

    public void setPageData() {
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

            if (response.getResponseStatus() == ResponseStatus.OK) {
                Type posterListType = new TypeToken<List<Poster>>() {}.getType();
                movieCards = gson.fromJson(response.getResponseMessage(), posterListType);
                seancesDate = new HashSet<>();
                for (Poster poster : movieCards) {
                    for (Seance seance : poster.getMovie().getSeances()) {
                        seancesDate.add(seance.getStartTime().toLocalDate());
                    }
                }
                if (!seancesDate.isEmpty()) {
                    ObservableList<String> dateList = FXCollections.observableArrayList();
                    for (LocalDate date : seancesDate) {
                        dateList.add(localDateToString(date));
                    }
                    dayBox.setItems(dateList);
                    dayBox.setValue(dayBox.getItems().getFirst());
                }
            }
            if (response.getResponseStatus() == ResponseStatus.ERROR) {
                //Добавить label на ошибку
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public User getUser() {
        return user;
    }

    public void getDataSeances(ActionEvent actionEvent) {
        seancesList.getChildren().clear();

        currDate = stringToLocalDate(dayBox.getValue().toString());

        currDaySeances.setText(dayBox.getValue().toString());

        if (movieCards.isEmpty()) {
            return;
        }

        List<Poster> dataSeances = new ArrayList<>();


        for (Poster poster : movieCards) {
            Poster currPoster = new Poster(poster);
            List<Seance> seances = new ArrayList<>();
            for (Seance seance : poster.getMovie().getSeances()) {
                if (seance.getStartTime().toLocalDate().isEqual(currDate)) {
                    seances.add(seance);
                }
            }
            if (!seances.isEmpty()) {
                currPoster.getMovie().setSeances(seances);
                dataSeances.add(currPoster);
            }
        }

        for (Poster poster : dataSeances) {
            loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/movie-card.fxml"));
            try {
                Node posterNode = loader.load();
                MovieCard controller = loader.getController();
                controller.setUser(user);
                controller.setPosterData(poster);
                posterNode.setId(poster.getMovie().getTitle());
                seancesList.getChildren().add(posterNode);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public String localDateToString(LocalDate date) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy", new Locale("ru"));
        String formattedDate = date.format(formatter);
        return formattedDate;
    }

    public LocalDate stringToLocalDate(String dateString) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy", new Locale("ru"));
        LocalDate date = LocalDate.parse(dateString, formatter);
        return date;
    }
}
