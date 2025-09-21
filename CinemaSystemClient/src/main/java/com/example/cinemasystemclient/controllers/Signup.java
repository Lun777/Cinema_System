package com.example.cinemasystemclient.controllers;

import com.example.cinemasystemclient.enums.RequestType;
import com.example.cinemasystemclient.enums.ResponseStatus;
import com.example.cinemasystemclient.schemas.User;
import com.example.cinemasystemclient.schemas.UserData;
import com.example.cinemasystemclient.utility.ClientSocket;
import com.example.cinemasystemclient.utility.Request;
import com.example.cinemasystemclient.utility.Response;
import com.example.cinemasystemclient.utility.adapters.LocalDateAdapter;
import com.example.cinemasystemclient.utility.adapters.LocalDateTimeAdapter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.paint.Paint;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Signup {
    @FXML
    private TextField loginField;
    @FXML
    private PasswordField passField1;
    @FXML
    private PasswordField passField2;
    @FXML
    private TextField emailField;
    @FXML
    private TextField fNameField;
    @FXML
    private TextField lNameField;
    @FXML
    private TextField phoneField;
    @FXML
    private RadioButton maleRadio;
    @FXML
    private RadioButton femaleRadio;
    @FXML
    private Button registerButton;
    @FXML
    private Hyperlink toLoginLink;
    @FXML
    private ToggleGroup genderToggleGroup;
    @FXML
    private Label passErrLabel1;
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
    private Label passErrLabel2;
    @FXML
    private Label serverErrLabel;
    @FXML
    public void initialize() {
        maleRadio.setSelected(true);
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

    public void registerPressed(ActionEvent event) throws IOException {
        User user = new User();
        user.setRole("User");
        UserData userData = new UserData();
        userData.setIconURL("https://t3.ftcdn.net/jpg/03/53/11/00/360_F_353110097_nbpmfn9iHlxef4EDIhXB1tdTD0lcWhG9.jpg");
        if (maleRadio.isSelected()) {
            userData.setGender("Male");
        } else {
            userData.setGender("Female");
        }
        user.setUserData(userData);

        if (loginField.getText().isBlank()) {
            changeErrFieldState(true, loginField, loginErrLabel, "Заполните логин");
            return;
        } else {
            changeErrFieldState(false, loginField, loginErrLabel, "");
            user.setLogin(loginField.getText());
        }

        if (passErrLabel2.getText().isBlank()) {
            changeErrFieldState(true, passField1, passErrLabel1, "Заполните пароль");
            return;
        } else {
            changeErrFieldState(false, passField1, passErrLabel1, "");
            user.setPassword(passField1.getText());
        }

        if (user.getPassword().length() < 7) {
            changeErrFieldState(true, passField1, passErrLabel1, "Не менее 7 символов");
            return;
        } else {
            changeErrFieldState(false, passField1, passErrLabel1, "");
        }

        if (!user.getPassword().equals(passField2.getText())) {
            changeErrFieldState(true, passField1, passErrLabel1, "Пароли не совпадают");
            changeErrFieldState(true, passField2, passErrLabel2, "Пароли не совпадают");
            return;
        } else {
            changeErrFieldState(false, passField1, passErrLabel1, "");
            changeErrFieldState(false, passField2, passErrLabel2, "");
        }

        if (fNameField.getText().isBlank()) {
            changeErrFieldState(true, fNameField, fNameErrLabel, "Заполните имя");
            return;
        } else {
            changeErrFieldState(false, fNameField, fNameErrLabel, "");
            userData.setFirstName(fNameField.getText());
        }

        if (lNameField.getText().isBlank()) {
            changeErrFieldState(true, lNameField, lNameErrLabel, "Заполните фамилию");
            return;
        } else {
            changeErrFieldState(false, lNameField, lNameErrLabel, "");
            userData.setLastName(lNameField.getText());
        }

        if (emailField.getText().isBlank()) {
            changeErrFieldState(true, emailField, emailErrLabel, "Заполните адрес почты");
            return;
        } else {
            changeErrFieldState(false, emailField, emailErrLabel, "");
            userData.setEmail(emailField.getText());
        }

        if (phoneField.getText().isBlank()) {
            changeErrFieldState(true, phoneField, phoneErrLabel, "Заполните номер телефона");
            return;
        } else {
            changeErrFieldState(false, phoneField, phoneErrLabel, "");
            userData.setPhone(phoneField.getText());
        }

        userData.setCash(0.00);

//        if (user.getLogin().equals("") || user.getPassword().equals("") ||
//                userData.getFirstName().equals("") || userData.getLastName().equals("")
//                || userData.getPhone().equals("") || userData.getEmail().equals("")) {
//            return;
//        }
        Gson gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
        Request request = new Request();
        request.setRequestMessage(gson.toJson(user));
        request.setRequestType(RequestType.SIGNUP);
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
            serverErrLabel.setVisible(true);
        } else {
            serverErrLabel.setVisible(false);
        }

        if (response.getResponseStatus() == ResponseStatus.OK) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/cinemasystemclient/personal_account.fxml"));
            Parent root = loader.load();
            PersonalAccount controller = loader.getController();
            controller.setUser(gson.fromJson(response.getResponseMessage(), User.class));
            Stage stage = (Stage) toLoginLink.getScene().getWindow();
            stage.setResizable(false);
            Scene newScene = new Scene(root);
            stage.setScene(newScene);
        }
    }

    public void toLoginPressed(ActionEvent event) throws IOException {
        Stage stage = (Stage) toLoginLink.getScene().getWindow();
        stage.setResizable(false);
        Parent root = FXMLLoader.load(getClass().getResource("/com/example/cinemasystemclient/login.fxml"));
        Scene newScene = new Scene(root);
        stage.setScene(newScene);
    }
}
