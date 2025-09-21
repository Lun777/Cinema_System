package com.example.cinemasystemclient.controllers;

import com.example.cinemasystemclient.enums.RequestType;
import com.example.cinemasystemclient.schemas.CinemaRoom;
import com.example.cinemasystemclient.schemas.Seance;
import com.example.cinemasystemclient.schemas.Ticket;
import com.example.cinemasystemclient.schemas.User;
import com.example.cinemasystemclient.utility.ClientSocket;
import com.example.cinemasystemclient.utility.Request;
import com.example.cinemasystemclient.utility.Response;
import com.example.cinemasystemclient.utility.adapters.LocalDateAdapter;
import com.example.cinemasystemclient.utility.adapters.LocalDateTimeAdapter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Locale;

public class UserTicket {
    @FXML
    private Label movieNameLabel;
    @FXML
    private Label seanceDateLabel;
    @FXML
    private Button printTicketButton;
    @FXML
    private Label placeLabel;

    private User user;
    private Seance seance;
    private CinemaRoom cinemaRoom;
    private Ticket ticket;

    public void setUser(User user) {
        this.user = user;
    }

    public void setSeance(Seance seance) {
        this.seance = seance;
    }

    public void setCinemaRoom(CinemaRoom cinemaRoom) {
        this.cinemaRoom = cinemaRoom;
    }

    public void setTicket(Ticket ticket) {
        this.ticket = ticket;
    }

    public void setData() {
        movieNameLabel.setText(movieNameLabel.getText() + seance.getMovie().getTitle());
        seanceDateLabel.setText(seanceDateLabel.getText() + localDateTimeToString(seance.getStartTime()));
        placeLabel.setText("Ряд: " + (Character.getNumericValue(ticket.getSeat().getRow()) - 9) + ", Место: " + ticket.getSeat().getSeatNumber());
    }

    public String localDateTimeToString(LocalDateTime dateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", new Locale("ru"));
        String formattedDateTime = dateTime.format(formatter);
        return formattedDateTime;
    }

    public void printTicket(ActionEvent actionEvent) {
        try {
            Gson gson = new GsonBuilder()
                    .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                    .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                    .create();
            Request request = new Request();
            request.setRequestMessage(gson.toJson(ticket));
            request.setRequestType(RequestType.GET_TICKET);
            ClientSocket.getInstance().getOut().println(gson.toJson(request));
            ClientSocket.getInstance().getOut().flush();

            String answer = ClientSocket.getInstance().getIn().readLine();
            Response response = gson.fromJson(answer, Response.class);

            byte[] pdfBytes = Base64.getDecoder().decode(response.getResponseMessage());

            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Сохранить билет");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF файлы", "*.pdf"));
            fileChooser.setInitialFileName("ticket.pdf");
            File selectedFile = fileChooser.showSaveDialog(null);

            if (selectedFile != null) {
                try (FileOutputStream outputStream = new FileOutputStream(selectedFile)) {
                    outputStream.write(pdfBytes);
                    System.out.println("Билет успешно сохранён: " + selectedFile.getAbsolutePath());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
