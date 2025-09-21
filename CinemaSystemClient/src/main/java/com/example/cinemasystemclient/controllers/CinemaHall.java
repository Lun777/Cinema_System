package com.example.cinemasystemclient.controllers;

import com.example.cinemasystemclient.enums.RequestType;
import com.example.cinemasystemclient.enums.ResponseStatus;
import com.example.cinemasystemclient.schemas.*;
import com.example.cinemasystemclient.utility.ClientSocket;
import com.example.cinemasystemclient.utility.Request;
import com.example.cinemasystemclient.utility.Response;
import com.example.cinemasystemclient.utility.adapters.LocalDateAdapter;
import com.example.cinemasystemclient.utility.adapters.LocalDateTimeAdapter;
import com.example.cinemasystemclient.utility.listeners.BalanceUpdateListener;
import com.example.cinemasystemclient.utility.listeners.ReservationListener;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class CinemaHall {
    @FXML
    private BorderPane rootPane;
    @FXML
    private Label timerLabel;
    @FXML
    private Button payButton;
    @FXML
    private VBox seatingArea;
    @FXML
    private VBox reservationManagement;
    @FXML
    private TextField loginField;
    @FXML
    private VBox payBlock;
    @FXML
    private Label loginErrLabel;
    @FXML
    private Label infoLoginLabel;
    @FXML
    private Label orderPriceLabel;
    @FXML
    private Label userCashLabel;
    @FXML
    private Label label1;
    @FXML
    private Label label2;

    private Timer reservationTimer;
    private LocalDateTime reservationEndTime;

    private User user;
    private CinemaRoom cinemaRoom;
    private Seance seance;
    private Movie movie;
    private List<SeatReservation> currReservations = new ArrayList<>();
    private Map<Integer, Circle> currFXMLReservationsMap = new HashMap<>();
    private ReservationListener reservationListener;
    private BalanceUpdateListener balanceUpdateListener;

    public void setOrderPriceLabel() {
        orderPriceLabel.setText(currReservations.size() * seance.getPrice() + " р.");
    }

    public void setUserCashLabel() {
        userCashLabel.setText(user.getUserData().getCash() + " р.");
    }

    public void setReservationListener(ReservationListener listener) {
        this.reservationListener = listener;
    }

    public void updateReservation(SeatReservation newReservation) {
        if (reservationListener != null) {
            reservationListener.onReservationUpdated(newReservation);
        }
    }

    public void deleteReservation(SeatReservation reservation) {
        if (reservationListener != null) {
            reservationListener.onReservationDeleted(reservation);
        }
    }

    public void insertTickets(List<Ticket> tickets) {
        if (reservationListener != null) {
            reservationListener.onTicketPaided(tickets);
        }
    }

    public void initializeSeats() {
        try {
            Gson gson = new GsonBuilder()
                    .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                    .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                    .create();
            Request request = new Request();
            request.setRequestMessage(gson.toJson(seance.getId()));
            request.setRequestType(RequestType.GET_SEANCE_RESERVATIONS);
            ClientSocket.getInstance().getOut().println(gson.toJson(request));
            ClientSocket.getInstance().getOut().flush();

            String answer = ClientSocket.getInstance().getIn().readLine();
            Response response = gson.fromJson(answer, Response.class);

            Type ReservationsListType = new TypeToken<List<SeatReservation>>() {}.getType();
            Type TicketsListType = new TypeToken<List<Ticket>>() {}.getType();

            List<SeatReservation> reservations = gson.fromJson(response.getResponseMessage(), ReservationsListType);

            request.setRequestMessage(gson.toJson(seance.getId()));
            request.setRequestType(RequestType.GET_SEANCE_TICKETS);
            ClientSocket.getInstance().getOut().println(gson.toJson(request));
            ClientSocket.getInstance().getOut().flush();

            answer = ClientSocket.getInstance().getIn().readLine();
            response = gson.fromJson(answer, Response.class);

            List<Ticket> tickets = gson.fromJson(response.getResponseMessage(), TicketsListType);

            if (user.getRole().equals("Worker")) {
                infoLoginLabel.setVisible(false);
                loginField.setVisible(false);
                orderPriceLabel.setVisible(false);
                userCashLabel.setVisible(false);
                label1.setVisible(false);
                label2.setVisible(false);
                payButton.setText("Получить билеты");
            } else {
                loginField.setText(user.getLogin());
            }

            seatingArea.getChildren().clear();
            int rows = cinemaRoom.getSeats().size() / 9;
            for (int i = 0; i < rows; i++) {
                HBox row = new HBox(10);
                row.setAlignment(javafx.geometry.Pos.CENTER);
                Label rowNumber = new Label("Ряд " + (i + 1));
                for (int j = 0; j < 9; j++) {
                    Seat seat = cinemaRoom.getSeats().get(i * 9 + j);
                    Circle seatCircle = new Circle(10);
                    boolean isReserved = reservations.stream()
                            .anyMatch(res -> res.getSeat().getId() == seat.getId());
                    boolean isBought = tickets.stream()
                            .anyMatch(ticket -> ticket.getSeat().getId() == seat.getId());
                    if (isReserved || isBought) {
                        if (currReservations.stream().anyMatch(reservation -> reservation.getSeat().getId() == seat.getId())) {
                            SeatReservation matchingReservation = currReservations.stream()
                                    .filter(reservation -> reservation.getSeat().getId() == seat.getId())
                                    .findFirst()
                                    .orElse(null);
                            seatCircle.setStyle("-fx-fill: red; -fx-cursor: hand;");
                            seatCircle.setOnMouseClicked(event -> reserveSeat(seat, seatCircle));
                            reservationEndTime = matchingReservation.getEndReservation();
                            startReservationTimer();
                            reservationManagement.setVisible(true);
                            currFXMLReservationsMap.put(matchingReservation.getId(), seatCircle);
                            payBlock.setVisible(true);
                        } else {
                            seatCircle.setStyle("-fx-fill: gray; -fx-cursor: default;");
                            seatCircle.setDisable(true);
                        }
                    } else {
                        seatCircle.setStyle("-fx-fill: green; -fx-cursor: hand;");
                        seatCircle.setOnMouseClicked(event -> reserveSeat(seat, seatCircle));
                    }
                    seatCircle.setId(seat.getRow() + String.valueOf(seat.getSeatNumber()));
                    row.getChildren().add(seatCircle);
                }
                setOrderPriceLabel();
                setUserCashLabel();
                seatingArea.getChildren().addAll(rowNumber, row);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void reserveSeat(Seat seat, Circle seatCircle) {
        //возможно нижеприведённый код оставить только для кассира и пользователя, а для админа сделать заглушку
        if ("red".equals(seatCircle.getStyle().split(";")[0].split(":")[1].trim())) {
            cancelReservation(seat, seatCircle);
            return;
        }

        if (currReservations.size() >= 5) {
            return;
        }

        try {
            SeatReservation newReservation = new SeatReservation();
            newReservation.setEndReservation(LocalDateTime.now().plusMinutes(30));
            newReservation.setSeat(seat);
            newReservation.setUser(user);
            newReservation.setSeance(seance);

            Gson gson = new GsonBuilder()
                    .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                    .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                    .create();
            Request request = new Request();
            request.setRequestMessage(gson.toJson(newReservation));
            request.setRequestType(RequestType.INSERT_RESERVATION);
            ClientSocket.getInstance().getOut().println(gson.toJson(request));
            ClientSocket.getInstance().getOut().flush();

            String answer = ClientSocket.getInstance().getIn().readLine();
            Response response = gson.fromJson(answer, Response.class);

            if (response.getResponseStatus() == ResponseStatus.OK) {
                seatCircle.setStyle("-fx-fill: red; -fx-cursor: hand;");
                reservationEndTime = LocalDateTime.now().plusMinutes(30);
                startReservationTimer();

                reservationManagement.setVisible(true);
                payBlock.setVisible(true);

                newReservation = gson.fromJson(response.getResponseMessage(), SeatReservation.class);
                currFXMLReservationsMap.put(newReservation.getId(), (Circle) seatingArea.lookup("#" + newReservation.getSeat().getRow() + newReservation.getSeat().getSeatNumber()));
                currReservations.add(newReservation);
                setOrderPriceLabel();
                updateReservation(newReservation);
            } else if (response.getResponseStatus() == ResponseStatus.UNIQUE_RESULT_ERROR) {
                System.out.println("Это место уже забронировано");
                //Обработка ошибки уникальности
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void cancelReservation(Seat seat, Circle seatCircle) {
        try {
            SeatReservation reservationToCancel = currReservations.stream().filter(reservation -> reservation.getSeat().getId() == seat.getId()).findFirst().get();
            Gson gson = new GsonBuilder()
                    .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                    .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                    .create();
            Request request = new Request();
            request.setRequestMessage(gson.toJson(reservationToCancel));
            request.setRequestType(RequestType.DELETE_RESERVATION);
            ClientSocket.getInstance().getOut().println(gson.toJson(request));
            ClientSocket.getInstance().getOut().flush();

            String answer = ClientSocket.getInstance().getIn().readLine();
            Response response = gson.fromJson(answer, Response.class);

            if (response.getResponseStatus() == ResponseStatus.OK) {
                currReservations.remove(reservationToCancel);
                currFXMLReservationsMap.remove(reservationToCancel.getId());
                setOrderPriceLabel();
                deleteReservation(reservationToCancel);

                seatCircle.setStyle("-fx-fill: green; -fx-cursor: hand;");

                if (currReservations.isEmpty() && reservationTimer != null) {
                    reservationTimer.cancel();
                    reservationTimer = null;
                    timerLabel.setText("30:00");
                    reservationManagement.setVisible(false);
                    payBlock.setVisible(false);
                }
            }

            System.out.println("Бронь для места " + seat.getRow() + "-" + seat.getSeatNumber() + " отменена.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void startReservationTimer() {
        if (reservationTimer != null) {
            reservationTimer.cancel();
        }
        reservationTimer = new Timer();
        reservationTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> updateTimer());
            }
        }, 0, 1000);
    }

    private void updateTimer() {
        Duration remaining = Duration.between(LocalDateTime.now(), reservationEndTime);
        if (remaining.isNegative() || remaining.isZero()) {
            reservationTimer.cancel();
            timerLabel.setText("00:00");
            for (SeatReservation reservation : currReservations) {
                cancelReservation(reservation.getSeat(), currFXMLReservationsMap.get(reservation.getId()));
            }
        } else {
            long minutes = remaining.toMinutes();
            long seconds = remaining.getSeconds() % 60;
            timerLabel.setText(String.format("%02d:%02d", minutes, seconds));
        }
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setCinemaRoom(CinemaRoom cinemaRoom) {
        this.cinemaRoom = cinemaRoom;
    }

    public void setSeance(Seance seance) {
        this.seance = seance;
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
    }

    public void setCurrReservations(List<SeatReservation> currReservations) {
        this.currReservations = currReservations;
    }

    public void setBalanceUpdateListener(BalanceUpdateListener listener) {
        this.balanceUpdateListener = listener;
    }

    public void changeErrFieldState(boolean isError, TextField tf, Label l, String lText) {
        if (isError) {
            l.setText(lText);
            l.setVisible(true);
            l.setTextFill(Paint.valueOf("#FA6700"));
            tf.setStyle("-fx-background-color: transparent; -fx-border-width: 0px 0px 2px 0px; -fx-border-color: #FA6700;");
        } else {
            l.setVisible(false);
            l.setTextFill(Paint.valueOf("#000000"));
            tf.setStyle("-fx-background-color: transparent; -fx-border-width: 0px 0px 2px 0px; -fx-border-color: #0598FF;");
        }
    }

    private void showPaymentSuccessModal() {
        Stage modalStage = new Stage();
        modalStage.setResizable(false);
        modalStage.initModality(Modality.APPLICATION_MODAL);
        modalStage.setTitle("Оплата успешна");

        Label messageLabel = new Label("Оплата прошла успешно!");
        messageLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Button closeButton = new Button("ОК");
        closeButton.setOnAction(e -> modalStage.close());

        VBox modalLayout = new VBox(20, messageLabel, closeButton);
        modalLayout.setAlignment(Pos.CENTER);
        modalLayout.setStyle("-fx-padding: 20; -fx-background-color: #f9f9f9;");

        Scene modalScene = new Scene(modalLayout, 300, 150);
        modalStage.setScene(modalScene);

        modalStage.showAndWait();
    }

    public void onPayButtonClick(ActionEvent actionEvent) {
        if (user.getRole().equals("User")) {
            String login = loginField.getText();
            if (user.getLogin().equals(login)) {
                if (user.getUserData().getCash() < seance.getPrice() * currReservations.size()) {
                    changeErrFieldState(true, loginField, loginErrLabel, "Недостаточно средств для оплаты");
                } else {
                    try {
                        List<Ticket> tickets = new ArrayList<>();
                        for (SeatReservation reservation : currReservations) {
                            Ticket ticket = new Ticket();
                            ticket.setPurchaseTime(LocalDateTime.now());
                            ticket.setSeance(seance);
                            ticket.setSeat(reservation.getSeat());
                            ticket.setUser(user);
                            Gson gson = new GsonBuilder()
                                    .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                                    .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                                    .create();
                            Request request = new Request();
                            request.setRequestMessage(gson.toJson(ticket));
                            request.setRequestType(RequestType.INSERT_TICKET);
                            ClientSocket.getInstance().getOut().println(gson.toJson(request));
                            ClientSocket.getInstance().getOut().flush();

                            String answer = ClientSocket.getInstance().getIn().readLine();
                            Response response = gson.fromJson(answer, Response.class);

                            if (response.getResponseStatus() == ResponseStatus.OK) {
                                user.getUserData().setCash(user.getUserData().getCash() - seance.getPrice());
                                if (balanceUpdateListener != null) {
                                    balanceUpdateListener.onBalanceUpdated(user.getUserData().getCash());
                                }
                                changeErrFieldState(false, loginField, loginErrLabel, "");
                                request.setRequestMessage(gson.toJson(reservation));
                                request.setRequestType(RequestType.DELETE_RESERVATION);
                                ClientSocket.getInstance().getOut().println(gson.toJson(request));
                                ClientSocket.getInstance().getOut().flush();

                                answer = ClientSocket.getInstance().getIn().readLine();
                                response = gson.fromJson(answer, Response.class);

                                if (response.getResponseStatus() == ResponseStatus.OK) {
                                    currFXMLReservationsMap.get(reservation.getId()).setStyle("-fx-fill: gray; -fx-cursor: default;");
                                    currFXMLReservationsMap.get(reservation.getId()).setDisable(true);
                                    tickets.add(ticket); //Возможно стоит сперва получить билет с сервера, так как в данном случае он будет без айдишника
                                    if (currReservations.isEmpty()) {
                                        reservationTimer.cancel();
                                        timerLabel.setText("00:00");
                                        reservationManagement.setVisible(false);
                                        payBlock.setVisible(false);
                                    }
                                }
                            } else {
                                changeErrFieldState(true, loginField, loginErrLabel, response.getResponseMessage());
                                return;
                            }
                        }
                        setOrderPriceLabel();
                        setUserCashLabel();
                        currReservations.clear();
                        currFXMLReservationsMap.clear();
                        insertTickets(tickets);
                        showPaymentSuccessModal();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        } else if (user.getRole().equals("Worker")) {
            String login = loginField.getText();
            try {
                Gson gson = new GsonBuilder()
                        .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                        .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                        .create();
                Request request = new Request();
                String answer;
                Response response = new Response();
                LocalDateTime purchaseTime = LocalDateTime.now();
                    for (SeatReservation reservation : currReservations) {
                        Ticket ticket = new Ticket();
                        ticket.setPurchaseTime(purchaseTime);
                        ticket.setSeance(seance);
                        ticket.setSeat(reservation.getSeat());
                        request.setRequestMessage(gson.toJson(ticket));
                        request.setRequestType(RequestType.INSERT_TICKET);
                        ClientSocket.getInstance().getOut().println(gson.toJson(request));
                        ClientSocket.getInstance().getOut().flush();

                        answer = ClientSocket.getInstance().getIn().readLine();
                        response = gson.fromJson(answer, Response.class);

                        if (response.getResponseStatus() == ResponseStatus.OK) {
                            Movie movie1 = new Movie(movie);
                            movie1.setSeances(null);
                            ticket.getSeance().setMovie(movie1);
                            request.setRequestMessage(gson.toJson(ticket));
                            request.setRequestType(RequestType.GET_TICKET);
                            ClientSocket.getInstance().getOut().println(gson.toJson(request));
                            ClientSocket.getInstance().getOut().flush();
                            answer = ClientSocket.getInstance().getIn().readLine();
                            response = gson.fromJson(answer, Response.class);
                            byte[] pdfBytes = Base64.getDecoder().decode(response.getResponseMessage());
                            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss", new Locale("ru"));
                            String fileName = purchaseTime.format(formatter);
                            String baseFilePath = "D:\\tickets\\ticket_" + fileName;
                            String filePath = baseFilePath + ".pdf";
                            int counter = 1;

                            while (Files.exists(Paths.get(filePath))) {
                                filePath = baseFilePath + "_" + counter + ".pdf";
                                counter++;
                            }

                            try (FileOutputStream outputStream = new FileOutputStream(filePath)) {
                                outputStream.write(pdfBytes);
                                System.out.println("Билет успешно сохранён: " + filePath);
                            } catch (Exception e) {
                                System.err.println("Ошибка при сохранении файла: " + e.getMessage());
                            }

                            changeErrFieldState(false, loginField, loginErrLabel, "");
                            request.setRequestMessage(gson.toJson(reservation));
                            request.setRequestType(RequestType.DELETE_RESERVATION);
                            ClientSocket.getInstance().getOut().println(gson.toJson(request));
                            ClientSocket.getInstance().getOut().flush();

                            answer = ClientSocket.getInstance().getIn().readLine();
                            response = gson.fromJson(answer, Response.class);

                            if (response.getResponseStatus() == ResponseStatus.OK) {
                                currFXMLReservationsMap.get(reservation.getId()).setStyle("-fx-fill: gray; -fx-cursor: default;");
                                currFXMLReservationsMap.get(reservation.getId()).setDisable(true);
                                if (currReservations.isEmpty()) {
                                    reservationTimer.cancel();
                                    timerLabel.setText("00:00");
                                    reservationManagement.setVisible(false);
                                    payBlock.setVisible(false);
                                }

                            }
                        } else {
                            changeErrFieldState(true, loginField, loginErrLabel, response.getResponseMessage());
                            return;
                        }
                    }
                    currReservations.clear();
                    currFXMLReservationsMap.clear();
                    showPaymentSuccessModal();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
