package com.example.cinemasystemclient.controllers.CRUD;

import com.example.cinemasystemclient.controllers.AdminPanel;
import com.example.cinemasystemclient.controllers.PersonalAccount;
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
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class AddUser {
    @FXML
    private TextField loginField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private ComboBox roleBox;
    @FXML
    private TextField firstNameLabel;
    @FXML
    private TextField lastNameLabel;
    @FXML
    private TextField phoneNumberLabel;
    @FXML
    private TextField emailLabel;
    @FXML
    private RadioButton maleRadio;
    @FXML
    private ToggleGroup genderToggleGroup;
    @FXML
    private RadioButton femaleRadio;
    @FXML
    private Button cancelButton;
    @FXML
    private Button addButton;

    @FXML
    public void initialize() {
        roleBox.getItems().addAll("User", "Worker");
        roleBox.setValue(roleBox.getItems().getFirst());
        maleRadio.setSelected(true);
    }


    public void closeModal(ActionEvent actionEvent) {
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        stage.close();
    }

    public void addUser(ActionEvent actionEvent) {
        if (loginField.getText().isBlank() || passwordField.getText().isBlank() || firstNameLabel.getText().isBlank() ||
                lastNameLabel.getText().isBlank() || phoneNumberLabel.getText().isBlank() || emailLabel.getText().isBlank()) {
            AdminPanel.showErrorModal("Пустое поле", "Все поля должны быть заполнены!");
            return;
        }

        if (passwordField.getText().length() < 7) {
            AdminPanel.showErrorModal("Длина пароля", "Пароль должен состоять не менее чем из 7-ми символов");
            return;
        }

        User user = new User();
        UserData userData = new UserData();
        user.setLogin(loginField.getText());
        user.setPassword(passwordField.getText());
        user.setRole(roleBox.getValue().toString());
        userData.setFirstName(firstNameLabel.getText());
        userData.setLastName(lastNameLabel.getText());
        userData.setPhone(phoneNumberLabel.getText());
        userData.setEmail(emailLabel.getText());
        if (maleRadio.isSelected()) {
            userData.setGender("Male");
        } else {
            userData.setGender("Female");
        }
        userData.setIconURL("https://t3.ftcdn.net/jpg/03/53/11/00/360_F_353110097_nbpmfn9iHlxef4EDIhXB1tdTD0lcWhG9.jpg");
        userData.setCash(0.00);
        user.setUserData(userData);

        try {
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
                AdminPanel.showErrorModal("Неправильный логин", response.getResponseMessage());
                return;
            }

            if (response.getResponseStatus() == ResponseStatus.BAD_EMAIL) {
                AdminPanel.showErrorModal("Неправильный email", response.getResponseMessage());
                return;
            }

            if (response.getResponseStatus() == ResponseStatus.BAD_PHONE) {
                AdminPanel.showErrorModal("Неправильный номер телефона", response.getResponseMessage());
                return;
            }

            if (response.getResponseStatus() == ResponseStatus.ERROR) {
                AdminPanel.showErrorModal("Ошибка сервера", response.getResponseMessage());
                return;
            }

            if (response.getResponseStatus() == ResponseStatus.OK) {
                AdminPanel.showSuccessModal("Добавление пользователя", "Пользователь успешно добавлен!");
                closeModal(actionEvent);
            }
        } catch (IOException e) {
            AdminPanel.showErrorModal("Непредвиденная ошибка", e.getMessage());
        }
    }
}
