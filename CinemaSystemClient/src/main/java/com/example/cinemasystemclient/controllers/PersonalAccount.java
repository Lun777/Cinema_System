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
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class PersonalAccount implements BalanceUpdateListener {
    @FXML
    private BorderPane root;
    @FXML
    private Label pictErrLabel;
    @FXML
    private Label loginErrLabel;
    @FXML
    private Label fNameErrLabel;
    @FXML
    private Label lNameErrLabel;
    @FXML
    private Label emailErrLabel;
    @FXML
    private Label phoneErrLabel;
    @FXML
    private Label oldPassErrLabel;
    @FXML
    private Label newPassErrLabel1;
    @FXML
    private Label newPassErrLabel2;
    @FXML
    private FontAwesomeIcon changePictIcon;
    @FXML
    private FontAwesomeIcon changeLoginIcon;
    @FXML
    private TextField pictureField;
    @FXML
    private TextField loginField;
    @FXML
    private Button savePictButton;
    @FXML
    private Button saveLoginButton;
    @FXML
    private Button cancelPictButton;
    @FXML
    private Button cancelLoginButton;
    @FXML
    private ImageView iconView;
    @FXML
    private Label loginLabel;
    @FXML
    private TextField phoneField;
    @FXML
    private TextField emailField;
    @FXML
    private TextField lNameField;
    @FXML
    private TextField fNameField;
    @FXML
    private Label fNameLabel;
    @FXML
    private Label emailLabel;
    @FXML
    private Label lNameLabel;
    @FXML
    private Label phoneLabel;
    @FXML
    private PasswordField oldPassField;
    @FXML
    private PasswordField newPassField1;
    @FXML
    private PasswordField newPassField2;
    @FXML
    private Label oldPassLabel;
    @FXML
    private Label newPassLabel1;
    @FXML
    private Label newPassLabel2;
    @FXML
    private Button saveButton1;
    @FXML
    private Button saveButton2;
    @FXML
    private Button changeButton1;
    @FXML
    private Button changeButton2;
    @FXML
    private Button cancelButton1;
    @FXML
    private Button cancelButton2;
    @FXML
    private Label cashLabel;
    @FXML
    private Button addCashButton;
    @FXML
    private Label addCashErrLabel;
    @FXML
    private Button deleteAccButton;
    @FXML
    private VBox tickets;
    @FXML
    private VBox reservations;
    @FXML
    private Label noTickets;
    @FXML
    private Label noReservations;

    Header headerController;
    private User user;
    private double cashBonus = 10.00;

    @FXML
    public void initialize() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/header.fxml"));
        Node headerNode = loader.load();
        headerController = loader.getController();
        root.setTop(headerNode);
    }

    @Override
    public void onBalanceUpdated(double newBalance) {
        cashLabel.setText(String.valueOf(newBalance));
    }

    public void setUser(User user) {
        this.user = user;
        loginLabel.setText(user.getLogin());
        loginField.setText(user.getLogin());
        iconView.setImage(new Image(user.getUserData().getIconURL(), true));
        iconView.setCache(true);
        pictureField.setText(user.getUserData().getIconURL());
        fNameField.setText(user.getUserData().getFirstName());
        lNameField.setText(user.getUserData().getLastName());
        emailField.setText(user.getUserData().getEmail());
        phoneField.setText(user.getUserData().getPhone());
        cashLabel.setText(String.valueOf(user.getUserData().getCash()));

        getTicketsAndReservations(user);
        headerController.setUser(user);
    }

    public void changeTextFieldStyle(TextField tf, String borderColor, boolean disable) {
        tf.setEditable(!disable);
        tf.setStyle(String.format("-fx-background-color: transparent; -fx-border-color: %s; -fx-border-width: 0px 0px 2px 0px;", borderColor));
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

    public void changeUserData(ActionEvent actionEvent) {
        changeButton1.setVisible(false);
        saveButton1.setVisible(true);
        cancelButton1.setVisible(true);
        changeTextFieldStyle(fNameField, "#0598ff", false);
        changeTextFieldStyle(lNameField, "#0598ff", false);
        changeTextFieldStyle(emailField, "#0598ff", false);
        changeTextFieldStyle(phoneField, "#0598ff", false);
    }

    public void changeUser(ActionEvent actionEvent) {
        changeButton2.setVisible(false);
        saveButton2.setVisible(true);
        cancelButton2.setVisible(true);
        changeTextFieldStyle(oldPassField, "#0598ff", false);
        changeTextFieldStyle(newPassField1, "#0598ff", false);
        changeTextFieldStyle(newPassField2, "#0598ff", false);

    }

    public void saveUserData(ActionEvent actionEvent) throws IOException {
        UserData changeUserData = new UserData(user.getUserData());
        changeUserData.setFirstName(fNameField.getText());
        changeUserData.setLastName(lNameField.getText());
        changeUserData.setEmail(emailField.getText());
        changeUserData.setPhone(phoneField.getText());

        if (changeUserData.getFirstName().isBlank()) {
            changeErrFieldState(true, fNameField, fNameErrLabel, "Заполните имя");
            return;
        } else {
            changeErrFieldState(false, fNameField, fNameErrLabel, "");
        }

        if (changeUserData.getLastName().isBlank()) {
            changeErrFieldState(true, lNameField, lNameErrLabel, "Заполните фамилию");
            return;
        } else {
            changeErrFieldState(false, lNameField, lNameErrLabel, "");
        }

        if (changeUserData.getEmail().isBlank()) {
            changeErrFieldState(true, emailField, emailErrLabel, "Заполните адрес почты");
            return;
        } else {
            changeErrFieldState(false, emailField, emailErrLabel, "");
        }

        if (changeUserData.getPhone().isBlank()) {
            changeErrFieldState(true, phoneField, phoneErrLabel, "Заполните номер телефона");
            return;
        } else {
            changeErrFieldState(false, phoneField, phoneErrLabel, "");
        }

        Gson gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
        Request request = new Request();
        request.setRequestMessage(gson.toJson(changeUserData));
        request.setRequestType(RequestType.UPDATE_USERDATA);
        ClientSocket.getInstance().getOut().println(gson.toJson(request));
        ClientSocket.getInstance().getOut().flush();

        String answer = ClientSocket.getInstance().getIn().readLine();
        Response response = gson.fromJson(answer, Response.class);

        if (response.getResponseStatus() == ResponseStatus.BAD_EMAIL) {
            changeErrFieldState(true, emailField, emailErrLabel, response.getResponseMessage());
            return;
        } else {
            changeErrFieldState(false, emailField, emailErrLabel, "");
        }

        if (response.getResponseStatus() == ResponseStatus.BAD_PHONE) {
            changeErrFieldState(true, phoneField, phoneErrLabel, response.getResponseMessage());
            return;
        } else {
            changeErrFieldState(false, phoneField, phoneErrLabel, "");
        }

        if (response.getResponseStatus() == ResponseStatus.ERROR) {
            System.out.println(response.getResponseMessage());
        }

        if (response.getResponseStatus() == ResponseStatus.OK) {
            user.setUserData(changeUserData);
            changeTextFieldStyle(fNameField, "#696969", true);
            changeTextFieldStyle(lNameField, "#696969", true);
            changeTextFieldStyle(emailField, "#696969", true);
            changeTextFieldStyle(phoneField, "#696969", true);
            saveButton1.setVisible(false);
            cancelButton1.setVisible(false);
            changeButton1.setVisible(true);
            fNameErrLabel.setVisible(false);
            lNameErrLabel.setVisible(false);
            emailErrLabel.setVisible(false);
            phoneErrLabel.setVisible(false);
        }
    }

    public void saveUserPassword(ActionEvent actionEvent) throws IOException {
        User changeUser = new User(user);

        if (oldPassField.getText().isBlank()) {
            changeErrFieldState(true, oldPassField, oldPassErrLabel, "Заполните пароль");
            return;
        } else {
            changeErrFieldState(false, oldPassField, oldPassErrLabel, "");
        }

        Gson gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
        Request request = new Request();
        request.setRequestMessage(gson.toJson(oldPassField.getText()));
        request.setRequestType(RequestType.CHECK_PASSWORD);
        ClientSocket.getInstance().getOut().println(gson.toJson(request));
        ClientSocket.getInstance().getOut().flush();

        String answer = ClientSocket.getInstance().getIn().readLine();
        Response response = gson.fromJson(answer, Response.class);

        if (response.getResponseStatus() == ResponseStatus.BAD_PASSWORD) {
            changeErrFieldState(true, oldPassField, oldPassErrLabel, response.getResponseMessage());
            return;
        } else {
            changeErrFieldState(false, oldPassField, oldPassErrLabel, "");
            changeUser.setPassword(oldPassField.getText());
        }

        if (newPassField1.getText().isBlank()) {
            changeErrFieldState(true, newPassField1, newPassErrLabel1, "Заполните новый пароль");
            return;
        } else {
            changeErrFieldState(false, newPassField1, newPassErrLabel1, "");
        }


        if (newPassField1.getText().length() < 7) {
            changeErrFieldState(true, newPassField1, newPassErrLabel1, "Не менее 7 символов");
            return;
        } else {
            changeErrFieldState(false, newPassField1, newPassErrLabel1, "");
        }

        if (!newPassField1.getText().equals(newPassField2.getText())) {
            changeErrFieldState(true, newPassField1, newPassErrLabel1, "Пароли не совпадают");
            changeErrFieldState(true, newPassField2, newPassErrLabel2, "Пароли не совпадают");
            return;
        } else {
            changeErrFieldState(false, newPassField1, newPassErrLabel1, "");
            changeErrFieldState(false, newPassField2, newPassErrLabel2, "");
        }

        if (changeUser.getPassword().equals(newPassField1.getText())) {
            changeErrFieldState(true, newPassField1, newPassErrLabel1, "Вы записали старый пароль");
            changeErrFieldState(true, newPassField2, newPassErrLabel2, "Вы записали старый пароль");
            return;
        } else {
            changeErrFieldState(false, newPassField1, newPassErrLabel1, "");
            changeErrFieldState(false, newPassField2, newPassErrLabel2, "");
        }

        changeUser.setPassword(newPassField1.getText());

        request.setRequestMessage(gson.toJson(changeUser));
        request.setRequestType(RequestType.UPDATE_USER_PASSWORD);
        ClientSocket.getInstance().getOut().println(gson.toJson(request));
        ClientSocket.getInstance().getOut().flush();

        answer = ClientSocket.getInstance().getIn().readLine();
        response = gson.fromJson(answer, Response.class);

        if (response.getResponseStatus() == ResponseStatus.ERROR) {
            System.out.println(response.getResponseMessage());
        }

        if (response.getResponseStatus() == ResponseStatus.OK) {
            oldPassField.setText("");
            newPassField1.setText("");
            newPassField2.setText("");
            user.setPassword(changeUser.getPassword());
            changeTextFieldStyle(oldPassField, "#696969", true);
            changeTextFieldStyle(newPassField1, "#696969", true);
            changeTextFieldStyle(newPassField2, "#696969", true);
            saveButton2.setVisible(false);
            cancelButton2.setVisible(false);
            changeButton2.setVisible(true);
            oldPassErrLabel.setVisible(false);
            newPassErrLabel1.setVisible(false);
            newPassErrLabel2.setVisible(false);
        }
    }

    public void cancelUserDataChange(ActionEvent actionEvent) {
        fNameField.setText(user.getUserData().getFirstName());
        lNameField.setText(user.getUserData().getLastName());
        emailField.setText(user.getUserData().getEmail());
        phoneField.setText(user.getUserData().getPhone());
        changeTextFieldStyle(fNameField, "#696969", true);
        changeTextFieldStyle(lNameField, "#696969", true);
        changeTextFieldStyle(emailField, "#696969", true);
        changeTextFieldStyle(phoneField, "#696969", true);
        saveButton1.setVisible(false);
        cancelButton1.setVisible(false);
        changeButton1.setVisible(true);
        fNameErrLabel.setVisible(false);
        lNameErrLabel.setVisible(false);
        emailErrLabel.setVisible(false);
        phoneErrLabel.setVisible(false);
    }

    public void cancelUserChange(ActionEvent actionEvent) {
        oldPassField.setText("");
        newPassField1.setText("");
        newPassField2.setText("");
        changeTextFieldStyle(oldPassField, "#696969", true);
        changeTextFieldStyle(newPassField1, "#696969", true);
        changeTextFieldStyle(newPassField2, "#696969", true);
        saveButton2.setVisible(false);
        cancelButton2.setVisible(false);
        changeButton2.setVisible(true);
        oldPassErrLabel.setVisible(false);
        newPassErrLabel1.setVisible(false);
        newPassErrLabel2.setVisible(false);
    }

    public void changeIcon(MouseEvent mouseEvent) {
        changePictIcon.setVisible(false);
        iconView.setVisible(false);
        savePictButton.setVisible(true);
        cancelPictButton.setVisible(true);
        pictureField.setVisible(true);
    }

    public void changeLogin(MouseEvent mouseEvent) {
        changeLoginIcon.setVisible(false);
        loginLabel.setVisible(false);
        saveLoginButton.setVisible(true);
        cancelLoginButton.setVisible(true);
        loginField.setVisible(true);
    }

    public void saveIcon(ActionEvent actionEvent) throws IOException {
        UserData changeUserData = new UserData(user.getUserData());

        if (pictureField.getText().isBlank()) {
            changeErrFieldState(true, pictureField, pictErrLabel, "Вставьте ссылку на картинку");
            return;
        } else {
            changeErrFieldState(false, pictureField, pictErrLabel, "");
        }

        changeUserData.setIconURL(pictureField.getText());

        Gson gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
        Request request = new Request();
        request.setRequestMessage(gson.toJson(changeUserData));
        request.setRequestType(RequestType.UPDATE_USER_ICON);
        ClientSocket.getInstance().getOut().println(gson.toJson(request));
        ClientSocket.getInstance().getOut().flush();

        String answer = ClientSocket.getInstance().getIn().readLine();
        Response response = gson.fromJson(answer, Response.class);

        if (response.getResponseStatus() == ResponseStatus.BAD_ICON) {
            changeErrFieldState(true, pictureField, pictErrLabel, response.getResponseMessage());
            return;
        } else {
            changeErrFieldState(false, pictureField, pictErrLabel, "");
        }

        if (response.getResponseStatus() == ResponseStatus.ERROR) {
            System.out.println(response.getResponseMessage());
        }

        if (response.getResponseStatus() == ResponseStatus.OK) {
            user.getUserData().setIconURL(changeUserData.getIconURL());
            iconView.setImage(new Image(changeUserData.getIconURL()));
            pictErrLabel.setVisible(false);
            savePictButton.setVisible(false);
            cancelPictButton.setVisible(false);
            changePictIcon.setVisible(true);
            pictureField.setVisible(false);
            iconView.setVisible(true);
        }
    }

    public void saveLogin(ActionEvent actionEvent) throws IOException {
        User changeUser = new User(user);

        if (loginField.getText().isBlank()) {
            changeErrFieldState(true, loginField, loginErrLabel, "Вставьте ссылку на картинку");
            return;
        } else {
            changeErrFieldState(false, loginField, loginErrLabel, "");
        }

        changeUser.setLogin(loginField.getText());

        Gson gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
        Request request = new Request();
        request.setRequestMessage(gson.toJson(changeUser));
        request.setRequestType(RequestType.UPDATE_USER_LOGIN);
        ClientSocket.getInstance().getOut().println(gson.toJson(request));
        ClientSocket.getInstance().getOut().flush();

        String answer = ClientSocket.getInstance().getIn().readLine();
        Response response = gson.fromJson(answer, Response.class);

        if (response.getResponseStatus() == ResponseStatus.BAD_LOGIN) {
            changeErrFieldState(true, loginField, loginErrLabel, response.getResponseMessage());
            return;
        } else {
            changeErrFieldState(false, loginField, loginErrLabel, "");
        }

        if (response.getResponseStatus() == ResponseStatus.ERROR) {
            System.out.println(response.getResponseMessage());
        }

        if (response.getResponseStatus() == ResponseStatus.OK) {
            user.setLogin(changeUser.getLogin());
            loginLabel.setText(changeUser.getLogin());
            loginErrLabel.setVisible(false);
            saveLoginButton.setVisible(false);
            cancelLoginButton.setVisible(false);
            changeLoginIcon.setVisible(true);
            loginField.setVisible(false);
            loginLabel.setVisible(true);
        }
    }

    public void cancelIcon(ActionEvent actionEvent) {
        pictureField.setText(user.getUserData().getIconURL());
        savePictButton.setVisible(false);
        cancelPictButton.setVisible(false);
        pictureField.setVisible(false);
        changeErrFieldState(false, pictureField, pictErrLabel, "");
        iconView.setVisible(true);
        changePictIcon.setVisible(true);
    }

    public void cancelLogin(ActionEvent actionEvent) {
        loginField.setText(user.getLogin());
        saveLoginButton.setVisible(false);
        cancelLoginButton.setVisible(false);
        loginField.setVisible(false);
        changeErrFieldState(false, loginField, loginErrLabel, "");
        loginErrLabel.setVisible(false);
        loginLabel.setVisible(true);
        changeLoginIcon.setVisible(true);
    }

    public void addCash(ActionEvent actionEvent) {
        try {
            UserData changeUserData = new UserData(user.getUserData());

            changeUserData.setCash(changeUserData.getCash() + cashBonus);

            Gson gson = new GsonBuilder()
                    .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                    .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                    .create();
            Request request = new Request();
            request.setRequestMessage(gson.toJson(changeUserData));
            request.setRequestType(RequestType.ADD_CASH);
            ClientSocket.getInstance().getOut().println(gson.toJson(request));
            ClientSocket.getInstance().getOut().flush();

            String answer = ClientSocket.getInstance().getIn().readLine();
            Response response = gson.fromJson(answer, Response.class);

            if (response.getResponseStatus() == ResponseStatus.OK) {
                user.getUserData().setCash(changeUserData.getCash());
                cashLabel.setText(String.valueOf(user.getUserData().getCash()));
                addCashErrLabel.setVisible(false);
                addCashErrLabel.setTextFill(Paint.valueOf("#000000"));
                addCashErrLabel.setText("");
            } else {
                changeErrFieldState(true, pictureField, pictErrLabel, response.getResponseMessage());
                addCashErrLabel.setText(response.getResponseMessage());
                addCashErrLabel.setTextFill(Paint.valueOf("#FA6700"));
                addCashErrLabel.setVisible(true);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showDeleteAccountModal(User user) {
        Stage modalStage = new Stage();
        modalStage.initModality(Modality.APPLICATION_MODAL);
        modalStage.setTitle("Удаление аккаунта");

        Label messageLabel = new Label("Вы уверены, что хотите удалить аккаунт? Это действие необратимо.");
        messageLabel.setWrapText(true);
        messageLabel.setStyle("-fx-font-size: 14px; -fx-text-alignment: center;");

        Button confirmButton = new Button("Подтвердить");
        confirmButton.setStyle("-fx-background-color: #d9534f; -fx-text-fill: white;");
        confirmButton.setOnAction(e -> {
            try {
                Gson gson = new GsonBuilder()
                        .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                        .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                        .create();
                Request request = new Request();
                request.setRequestMessage(gson.toJson(user));
                request.setRequestType(RequestType.DELETE_USER_ACCOUNT);
                ClientSocket.getInstance().getOut().println(gson.toJson(request));
                ClientSocket.getInstance().getOut().flush();

                String answer = ClientSocket.getInstance().getIn().readLine();
                Response response = gson.fromJson(answer, Response.class);

                if (response.getResponseStatus() == ResponseStatus.OK) {
                    headerController.getLogoutPage(null);
                    modalStage.close();
                }
            } catch (IOException exception) {
                exception.printStackTrace();
            }
        });

        Button cancelButton = new Button("Отмена");
        cancelButton.setOnAction(e -> modalStage.close());

        HBox buttonLayout = new HBox(10, confirmButton, cancelButton);
        buttonLayout.setAlignment(Pos.CENTER);

        VBox modalLayout = new VBox(20, messageLabel, buttonLayout);
        modalLayout.setAlignment(Pos.CENTER);
        modalLayout.setStyle("-fx-padding: 20; -fx-background-color: #f9f9f9;");

        Scene modalScene = new Scene(modalLayout, 400, 200);
        modalStage.setScene(modalScene);
        modalStage.showAndWait();
    }

    public void deleteAcc(ActionEvent actionEvent) {
        showDeleteAccountModal(user);
    }

    private void getTicketsAndReservations(User user) {
        try {
            Gson gson = new GsonBuilder()
                    .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                    .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                    .create();
            Request request = new Request();
            request.setRequestMessage(gson.toJson(user));
            request.setRequestType(RequestType.GET_USER_RESERVATIONS);
            ClientSocket.getInstance().getOut().println(gson.toJson(request));
            ClientSocket.getInstance().getOut().flush();

            String answer = ClientSocket.getInstance().getIn().readLine();
            Response response = gson.fromJson(answer, Response.class);

            Map<Integer, List<SeatReservation>> userReservationsMap = gson.fromJson(response.getResponseMessage(), new TypeToken<Map<Integer, List<SeatReservation>>>() {}.getType());

            request.setRequestType(RequestType.GET_USER_TICKETS);
            ClientSocket.getInstance().getOut().println(gson.toJson(request));
            ClientSocket.getInstance().getOut().flush();

            answer = ClientSocket.getInstance().getIn().readLine();
            response = gson.fromJson(answer, Response.class);

            Map<Integer, Ticket> userTicketsMap = gson.fromJson(response.getResponseMessage(), new TypeToken<Map<Integer, Ticket>>() {}.getType());

            if (!userReservationsMap.isEmpty()) {
                noReservations.setVisible(false);
                for (Integer i : userReservationsMap.keySet()) {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/userReservation.fxml"));
                    try {
                        Node posterNode = loader.load();
                        UserReservation controller = loader.getController();
                        controller.setThisNode(posterNode);
                        controller.setParentContainer(reservations);
                        controller.setTicketContainer(tickets);
                        List<SeatReservation> userReservations = userReservationsMap.get(i);
                        controller.setUser(user);
                        controller.setSeance(userReservations.getFirst().getSeance());
                        controller.setCinemaRoom(userReservations.getFirst().getSeance().getCinemaRoom());
                        controller.setCurrReservations(userReservations);
                        controller.setThisController(controller);
                        controller.setData();
                        controller.setBalanceUpdateListener(this);
                        reservations.getChildren().add(posterNode);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }

            if (!userTicketsMap.isEmpty()) {
                noTickets.setVisible(false);
                for (Integer i : userTicketsMap.keySet()) {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/userTicket.fxml"));
                    try {
                        Node posterNode = loader.load();
                        UserTicket controller = loader.getController();
                        Ticket ticket = userTicketsMap.get(i);
                        controller.setUser(user);
                        controller.setSeance(ticket.getSeance());
                        controller.setCinemaRoom(ticket.getSeance().getCinemaRoom());
                        controller.setTicket(ticket);
                        controller.setData();
                        tickets.getChildren().add(posterNode);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
