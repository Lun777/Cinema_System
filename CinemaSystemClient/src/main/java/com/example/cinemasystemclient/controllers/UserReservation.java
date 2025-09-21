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
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class UserReservation {
    @FXML
    private Label movieNameLabel;
    @FXML
    private Label seanceDateLabel;
    @FXML
    private Button loadCinemaRoomButton;
    @FXML
    private Button cancelReservationButton;
    @FXML
    private Label priceLabel;

    private Node thisNode;
    private VBox parentContainer;
    private VBox ticketContainer;

    private User user;
    private Seance seance;
    private CinemaRoom cinemaRoom;
    private List<SeatReservation> currReservations = new ArrayList<>();
    private UserReservation thisController;
    private BalanceUpdateListener balanceUpdateListener;

    public void setThisNode(Node thisNode) {
        this.thisNode = thisNode;
    }

    public void setParentContainer(VBox parentContainer) {
        this.parentContainer = parentContainer;
    }

    public void setTicketContainer(VBox ticketContainer) {
        this.ticketContainer = ticketContainer;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setSeance(Seance seance) {
        this.seance = seance;
    }

    public void setCinemaRoom(CinemaRoom cinemaRoom) {
        this.cinemaRoom = cinemaRoom;
    }

    public void setCurrReservations(List<SeatReservation> reservations) {
        this.currReservations = reservations;
    }

    public void addReservation(SeatReservation reservation) {
        currReservations.add(reservation);
    }

    public void setThisController(UserReservation thisController) {
        this.thisController = thisController;
    }

    public void setBalanceUpdateListener(BalanceUpdateListener listener) {
        this.balanceUpdateListener = listener;
    }

    public void setData() {
        movieNameLabel.setText("Фильм: " + seance.getMovie().getTitle());
        seanceDateLabel.setText("Сеанс: " + localDateTimeToString(seance.getStartTime()) + ". ");
        String seanceDateLabelText = seanceDateLabel.getText();
        for (SeatReservation reservation : currReservations) {
            seanceDateLabelText = seanceDateLabelText + "Ряд: " + (Character.getNumericValue(reservation.getSeat().getRow()) - 9) + ", Место: " + reservation.getSeat().getSeatNumber() + ", ";
        }
        seanceDateLabelText = seanceDateLabelText.substring(0, seanceDateLabelText.length() - 2);
        seanceDateLabelText = seanceDateLabelText + ".";
        seanceDateLabel.setText(seanceDateLabelText);
        priceLabel.setText("Цена: " + seance.getPrice() * currReservations.size());
    }

    public String localDateTimeToString(LocalDateTime dateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", new Locale("ru"));
        String formattedDateTime = dateTime.format(formatter);
        return formattedDateTime;
    }

    public void getCinemaRoom(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/cinema-hall.fxml"));
            Parent root = loader.load();
            CinemaHall controller = loader.getController();
            controller.setUser(user);
            controller.setCinemaRoom(cinemaRoom);
            controller.setSeance(seance);
            controller.setCurrReservations(currReservations);
            controller.setBalanceUpdateListener(balanceUpdateListener);

            controller.setReservationListener(new ReservationListener() {
                @Override
                public void onReservationUpdated(SeatReservation newReservation) {
                    Platform.runLater(() -> {
                        updateReservationNode(newReservation);
                    });
                }

                @Override
                public void onReservationDeleted(SeatReservation reservation) {
                    Platform.runLater(() -> {
                        deleteReservationNode(reservation);
                    });
                }

                @Override
                public void onTicketPaided(List<Ticket> tickets) {
                    Platform.runLater(() -> {
                        insertTicketNodes(tickets);
                    });
                }
            });

            controller.initializeSeats();

            Stage stage = new Stage();
            stage.setResizable(false);
            stage.setTitle("Кинозал: " + seance.getCinemaRoom().getCinemaRoomName());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.setResizable(false);

            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void cancelReservation(ActionEvent actionEvent) {
        try {
            for (SeatReservation reservation : currReservations) {
                Gson gson = new GsonBuilder()
                        .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                        .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                        .create();
                Request request = new Request();
                request.setRequestMessage(gson.toJson(reservation));
                request.setRequestType(RequestType.DELETE_RESERVATION);
                ClientSocket.getInstance().getOut().println(gson.toJson(request));
                ClientSocket.getInstance().getOut().flush();

                String answer = ClientSocket.getInstance().getIn().readLine();
                Response response = gson.fromJson(answer, Response.class);

            }
            currReservations.clear();
            if (parentContainer != null && thisNode != null) {
                parentContainer.getChildren().remove(thisNode);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void updateReservationNode(SeatReservation newReservation) {
        if (thisNode == null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/userReservation.fxml"));
                Node newNode = loader.load();
                UserReservation controller = loader.getController();
                controller.setThisNode(newNode);
                controller.setParentContainer(parentContainer);
                newReservation.setSeance(seance);
                controller.setUser(user);
                controller.setSeance(newReservation.getSeance());
                controller.setCinemaRoom(newReservation.getSeance().getCinemaRoom());
                controller.setCurrReservations(currReservations);
                controller.setData();
                parentContainer.getChildren().add(newNode);

                thisNode = newNode;
                thisController = controller;
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            thisController.setData();
        }

    }

    private void deleteReservationNode(SeatReservation reservation) {
        if (currReservations.isEmpty()) {
            if (parentContainer != null && thisNode != null) {
                parentContainer.getChildren().remove(thisNode);
                thisNode = null;
            }
        } else {
            thisController.setData();
        }
    }

    private void insertTicketNodes(List<Ticket> tickets) {
        if (parentContainer != null && thisNode != null) {
            parentContainer.getChildren().remove(thisNode);
            thisNode = null;
            for (Ticket ticket : tickets) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/userTicket.fxml"));
                try {
                    Node posterNode = loader.load();
                    UserTicket controller = loader.getController();
                    controller.setUser(user);
                    controller.setSeance(seance);
                    controller.setCinemaRoom(cinemaRoom);
                    controller.setTicket(ticket);
                    controller.setData();
                    ticketContainer.getChildren().add(posterNode);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
