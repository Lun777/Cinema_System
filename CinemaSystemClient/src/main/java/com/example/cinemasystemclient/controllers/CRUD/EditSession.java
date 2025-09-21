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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EditSession {
    @FXML
    private ComboBox seanceBox;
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
    private Button saveButton;

    private Gson gson;
    private Request request;
    private Response response;
    private BufferedReader in;
    private PrintWriter out;

    List<Seance> seances = new ArrayList<>();
    List<Movie> movies = new ArrayList<>();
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
            request.setRequestType(RequestType.GET_ALL_SEANCES);
            request.setRequestMessage("");
            out.println(gson.toJson(request));
            out.flush();

            String answer = in.readLine();
            response = gson.fromJson(answer, Response.class);

            if (response.getResponseStatus() == ResponseStatus.ERROR) {
                AdminPanel.showErrorModal("Ошибка сервера", response.getResponseMessage());
                return;
            }

            Type SeanceListType = new TypeToken<List<Seance>>() {}.getType();

            seances = gson.fromJson(response.getResponseMessage(), SeanceListType);

            if (seances.isEmpty()) {
                AdminPanel.showErrorModal("Невозможность удаления объекта", "Список сеансов пуст");
                Stage stage = (Stage) ((Node) seanceBox).getScene().getWindow();
                stage.close();
            }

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

            request.setRequestType(RequestType.GET_ALL_MOVIES);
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

            for (CinemaRoom cinemaRoom : cinemaRooms) {
                cinemaRoomBox.getItems().add(cinemaRoom.getCinemaRoomName());
            }

            for (Seance seance : seances) {
                seanceBox.getItems().add(localDateTimeToString(seance.getStartTime()));
            }

            seanceBox.setValue(seanceBox.getItems().get(0));
            changeSeanceInfo(new ActionEvent());
        } catch (IOException e) {
            AdminPanel.showErrorModal("Непредвиденная ошибка", e.getMessage());
        }
    }

    public String localDateTimeToString(LocalDateTime dateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", new Locale("ru"));
        String formattedDateTime = dateTime.format(formatter);
        return formattedDateTime;
    }

    public LocalDateTime stringToLocalDateTime(String dateTimeString) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", new Locale("ru"));
        LocalDateTime dateTime = LocalDateTime.parse(dateTimeString, formatter);
        return dateTime;
    }

    public void changeSeanceInfo(ActionEvent actionEvent) {
        Seance chosenSeance = seances.stream().filter(seance -> seance.getStartTime().equals(stringToLocalDateTime(seanceBox.getValue().toString()))).findFirst().get();
        priceField.setText(String.valueOf(chosenSeance.getPrice()));
        beginYearsBox.setValue(String.valueOf(chosenSeance.getStartTime().getYear()));
        beginMonthsBox.setValue(String.valueOf(chosenSeance.getStartTime().getMonth()));
        getBeginDays(new ActionEvent());
        beginDaysBox.setValue(String.valueOf(chosenSeance.getStartTime().getDayOfMonth()));
        beginHoursBox.setValue(String.valueOf(chosenSeance.getStartTime().getHour()));
        beginMinutesBox.setValue(String.valueOf(chosenSeance.getStartTime().getMinute()));
        endYearsBox.setValue(String.valueOf(chosenSeance.getEndTime().getYear()));
        endMonthsBox.setValue(String.valueOf(chosenSeance.getEndTime().getMonth()));
        getEndDays(new ActionEvent());
        endDaysBox.setValue(String.valueOf(chosenSeance.getEndTime().getDayOfMonth()));
        endHoursBox.setValue(String.valueOf(chosenSeance.getEndTime().getHour()));
        endMinutesBox.setValue(String.valueOf(chosenSeance.getEndTime().getMinute()));
        movieBox.setValue(chosenSeance.getMovie().getTitle());
        cinemaRoomBox.setValue(chosenSeance.getCinemaRoom().getCinemaRoomName());
    }

    public void getBeginDays(ActionEvent actionEvent) {
        if (beginMonthsBox.getValue() != null && beginYearsBox.getValue() != null) {
            beginDaysBox.getItems().clear();
            int daysCount = YearMonth.of(Integer.parseInt(beginYearsBox.getValue().toString()), Month.valueOf(beginMonthsBox.getValue().toString())).lengthOfMonth();
            for (int i = 1; i <= daysCount; i++) {
                beginDaysBox.getItems().add(String.valueOf(i));
            }
            beginDaysBox.setValue(beginDaysBox.getItems().get(0));
        }
    }

    public void getEndDays(ActionEvent actionEvent) {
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

    public void saveSeance(ActionEvent actionEvent) {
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

        Seance chosenSeance = seances.stream().filter(seance -> seance.getStartTime().equals(stringToLocalDateTime(seanceBox.getValue().toString()))).findFirst().get();

        Seance seance = new Seance();
        seance.setId(chosenSeance.getId());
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
        seance.setMovie(movies.stream().filter(movie -> movie.getTitle().equals(movieBox.getValue().toString())).findFirst().get());
        seance.setCinemaRoom(cinemaRooms.stream().filter(room -> room.getCinemaRoomName().equals(cinemaRoomBox.getValue().toString())).findFirst().get());

        try {
            request.setRequestType(RequestType.UPDATE_SEANCE);
            request.setRequestMessage(gson.toJson(seance));
            out.println(gson.toJson(request));
            out.flush();

            String answer = in.readLine();
            response = gson.fromJson(answer, Response.class);

            if (response.getResponseStatus() == ResponseStatus.BAD_TIME) {
                AdminPanel.showErrorModal("Наложение расписания", "В данный промежуток времени в этом кинозале уже запланирован фильм");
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
                AdminPanel.showSuccessModal("Изменение сеанса", "Сеанс успешно обновлён!");
                closeModal(actionEvent);
            }
        } catch (IOException e) {
            AdminPanel.showErrorModal("Непредвиденная ошибка", e.getMessage());
        }
    }
}
