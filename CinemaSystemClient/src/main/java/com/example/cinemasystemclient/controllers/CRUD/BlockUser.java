package com.example.cinemasystemclient.controllers.CRUD;

import com.example.cinemasystemclient.controllers.AdminPanel;
import com.example.cinemasystemclient.enums.RequestType;
import com.example.cinemasystemclient.enums.ResponseStatus;
import com.example.cinemasystemclient.schemas.User;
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
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BlockUser {
    @FXML
    private ComboBox userBox;
    @FXML
    private RadioButton blockButton;
    @FXML
    private RadioButton unblockButton;
    @FXML
    private Button cancelButton;
    @FXML
    private Button applyButton;

    private ToggleGroup actionGroup;

    private Gson gson;
    private Request request;
    private Response response;
    private BufferedReader in;
    private PrintWriter out;

    List<User> users = new ArrayList<>();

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
            request.setRequestType(RequestType.GET_ALL_USERS);
            request.setRequestMessage("");
            out.println(gson.toJson(request));
            out.flush();

            String answer = in.readLine();
            response = gson.fromJson(answer, Response.class);

            if (response.getResponseStatus() == ResponseStatus.ERROR) {
                AdminPanel.showErrorModal("Ошибка сервера", response.getResponseMessage());
                return;
            }

            Type UserListType = new TypeToken<List<User>>() {}.getType();

            users = gson.fromJson(response.getResponseMessage(), UserListType);

            if (users.isEmpty()) {
                AdminPanel.showErrorModal("Невозможность блокировки пользователя", "Список пользователей пуст");
                Stage stage = (Stage) ((Node) userBox).getScene().getWindow();
                stage.close();
            }

            for (User user : users) {
                userBox.getItems().add(user.getLogin());
            }

            userBox.setValue(userBox.getItems().get(0));

            actionGroup = new ToggleGroup();

            blockButton.setToggleGroup(actionGroup);
            unblockButton.setToggleGroup(actionGroup);

            blockButton.setSelected(true);
        } catch (IOException e) {
            AdminPanel.showErrorModal("Непредвиденная ошибка", e.getMessage());
        }
    }

    public void closeModal(ActionEvent actionEvent) {
        Stage stage = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
        stage.close();
    }

    public void blockUser(ActionEvent actionEvent) {
        try {
            User chosenUser = users.stream().filter(user -> user.getLogin().equals(userBox.getValue())).findFirst().get();
            if (blockButton.isSelected()) {
                if (chosenUser.isBlocked()) {
                    AdminPanel.showErrorModal("Ошибка выполнения", "Данный пользователь уже заблокирован!");
                    return;
                }
                chosenUser.setBlocked(true);

                request.setRequestType(RequestType.UPDATE_USER_BLOCK_STATUS);
                request.setRequestMessage(gson.toJson(chosenUser));
                out.println(gson.toJson(request));
                out.flush();

                String answer = in.readLine();
                response = gson.fromJson(answer, Response.class);

                if (response.getResponseStatus() == ResponseStatus.OK) {
                    AdminPanel.showSuccessModal("Блокировка пользователя", "Пользователь успешно заблокирован!");
                    closeModal(actionEvent);
                }
            } else {
                if (!chosenUser.isBlocked()) {
                    AdminPanel.showErrorModal("Ошибка выполнения", "Данный пользователь уже разблокирован!");
                    return;
                }
                chosenUser.setBlocked(false);

                request.setRequestType(RequestType.UPDATE_USER_BLOCK_STATUS);
                request.setRequestMessage(gson.toJson(chosenUser));
                out.println(gson.toJson(request));
                out.flush();

                String answer = in.readLine();
                response = gson.fromJson(answer, Response.class);

                if (response.getResponseStatus() == ResponseStatus.OK) {
                    AdminPanel.showSuccessModal("Разблокировка пользователя", "Пользователь успешно разблокирован!");
                    closeModal(actionEvent);
                }
            }
        } catch (IOException e) {
            AdminPanel.showErrorModal("Непредвиденная ошибка", e.getMessage());
        }
    }
}
