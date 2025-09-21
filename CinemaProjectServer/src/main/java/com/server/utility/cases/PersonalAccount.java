package com.server.utility.cases;

import com.google.gson.Gson;
import com.server.enums.ResponseStatus;
import com.server.rules.Validator;
import com.server.schemas.User;
import com.server.schemas.UserData;
import com.server.service.UserDataService;
import com.server.service.UserService;
import com.server.utility.PasswordHasher;
import com.server.utility.Request;
import com.server.utility.Response;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;

public class PersonalAccount {
    public void updateUserData(Gson gson, Request request, Response response, UserDataService userDataService, User currUser) {
        UserData newUserData = gson.fromJson(request.getRequestMessage(), UserData.class);
        if (!Validator.checkEmail(newUserData.getEmail())) {
            response.setResponseStatus(ResponseStatus.BAD_EMAIL);
            response.setResponseMessage("Неправильный формат эл. почты");
            return;
        }
        if (!Validator.checkPhone(newUserData.getPhone())) {
            response.setResponseStatus(ResponseStatus.BAD_PHONE);
            response.setResponseMessage("Неправильный формат номера телефона");
            return;
        }
        UserData currUserData = new UserData(currUser.getUserData());
        currUserData.setFirstName(newUserData.getFirstName());
        currUserData.setLastName(newUserData.getLastName());
        currUserData.setEmail(newUserData.getEmail());
        currUserData.setPhone(newUserData.getPhone());
        try {
            userDataService.updateObject(currUserData);
            response.setResponseStatus(ResponseStatus.OK);
            response.setResponseMessage("");
            currUser.setUserData(currUserData);
        } catch (Exception e) {
            response.setResponseStatus(ResponseStatus.ERROR);
            response.setResponseMessage(e.getMessage());
        }
    }

    public void updateUserPassword(Gson gson, Request request, Response response, UserService userService, User currUser) {
        User newUser = gson.fromJson(request.getRequestMessage(), User.class);
        if (PasswordHasher.checkPassword(newUser.getPassword(), currUser.getPassword())) {
            response.setResponseStatus(ResponseStatus.BAD_PASSWORD);
            response.setResponseMessage("Нельзя изменить на старый пароль");
            return;
        }
        User updateUser = new User(currUser);
        updateUser.setPassword(PasswordHasher.hashPassword(newUser.getPassword()));
        try {
            userService.updateObject(updateUser);
            response.setResponseStatus(ResponseStatus.OK);
            response.setResponseMessage("");
            currUser = updateUser;
        } catch (Exception e) {
            response.setResponseStatus(ResponseStatus.ERROR);
            response.setResponseMessage(e.getMessage());
        }
    }

    public void checkPass(Gson gson, Request request, Response response, String hashedPassword) {
        String passToCheck = gson.fromJson(request.getRequestMessage(), String.class);
        if (PasswordHasher.checkPassword(passToCheck, hashedPassword)) {
            response.setResponseStatus(ResponseStatus.OK);
            response.setResponseMessage("");
        } else {
            response.setResponseStatus(ResponseStatus.BAD_PASSWORD);
            response.setResponseMessage("Пароль неверный");
        }
    }

    public void updateUserIcon(Gson gson, Request request, Response response, UserDataService userDataService, User currUser) {
        UserData newUserData = gson.fromJson(request.getRequestMessage(), UserData.class);
        if (!Validator.checkIconURL(newUserData.getIconURL())) {
            response.setResponseStatus(ResponseStatus.BAD_ICON);
            response.setResponseMessage("Форматы .jp(e)g, .png");
            return;
        }
        try {
            URL url = new URL(newUserData.getIconURL());
            BufferedImage image = ImageIO.read(url);
        } catch (IOException e) {
            response.setResponseStatus(ResponseStatus.BAD_ICON);
            response.setResponseMessage("Нерабочая ссылка на фотографию");
            return;
        }
        UserData currUserData = new UserData(currUser.getUserData());
        currUserData.setIconURL(newUserData.getIconURL());
        try {
            userDataService.updateObject(currUserData);
            response.setResponseStatus(ResponseStatus.OK);
            response.setResponseMessage("");
            currUser.setUserData(currUserData);
        } catch (Exception e) {
            response.setResponseStatus(ResponseStatus.ERROR);
            response.setResponseMessage(e.getMessage());
        }
    }

    public void updateLogin(Gson gson, Request request, Response response, UserService userService, User currUser) {
        User newUser = gson.fromJson(request.getRequestMessage(), User.class);
        try {
            User userInDB = userService.findObjectLogin(newUser.getLogin());
            if (userInDB != null) {
                if (newUser.getLogin().equals(currUser.getLogin())) {
                    response.setResponseStatus(ResponseStatus.OK);
                    response.setResponseMessage("");
                    return;
                }
                response.setResponseStatus(ResponseStatus.BAD_LOGIN);
                response.setResponseMessage("Такой логин уже существует");
                return;
            }
            User updateUser = new User(currUser);
            updateUser.setLogin(newUser.getLogin());
            userService.updateObject(updateUser);
            response.setResponseStatus(ResponseStatus.OK);
            response.setResponseMessage("");
            currUser = updateUser;
        } catch (Exception e) {
            response.setResponseStatus(ResponseStatus.ERROR);
            response.setResponseMessage(e.getMessage());
        }
    }

    public void addCash(Gson gson, Request request, Response response, UserDataService userDataService, User currUser) {
        UserData newUserData = gson.fromJson(request.getRequestMessage(), UserData.class);
        UserData currUserData = new UserData(currUser.getUserData());
        currUserData.setCash(newUserData.getCash());
        try {
            userDataService.updateObject(currUserData);
            response.setResponseStatus(ResponseStatus.OK);
            response.setResponseMessage("");
            currUser.setUserData(currUserData);
        } catch (Exception e) {
            response.setResponseStatus(ResponseStatus.ERROR);
            response.setResponseMessage("Не удалось обновить баланс");
        }
    }
}
