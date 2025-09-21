package com.server.utility.cases;

import com.google.gson.Gson;
import com.server.enums.ResponseStatus;
import com.server.rules.Validator;
import com.server.schemas.User;
import com.server.service.UserDataService;
import com.server.service.UserService;
import com.server.utility.PasswordHasher;
import com.server.utility.Request;
import com.server.utility.Response;
import com.server.rules.UniqueFieldException;

public class Signup {
    public User register(Gson gson, Request request, Response response,
                         UserDataService userDataService, UserService userService) {
        User user = gson.fromJson(request.getRequestMessage(), User.class);
        if (user.getLogin().equals("")) {
            response.setResponseStatus(ResponseStatus.BAD_LOGIN);
            response.setResponseMessage("Логин не может быть пустым");
            return null;
        }
        if (user.getPassword().equals("")) {
            response.setResponseStatus(ResponseStatus.BAD_PASSWORD);
            response.setResponseMessage("Пароль не может быть пустым");
            return null;
        }
        if (!Validator.checkEmail(user.getUserData().getEmail())) {
            response.setResponseStatus(ResponseStatus.BAD_EMAIL);
            response.setResponseMessage("Неправильный формат эл. почты");
            return null;
        }
        if (!Validator.checkPhone(user.getUserData().getPhone())) {
            response.setResponseStatus(ResponseStatus.BAD_PHONE);
            response.setResponseMessage("Неправильный формат номера телефона");
            return null;
        }
        user.setPassword(PasswordHasher.hashPassword(user.getPassword()));
        User newUser = null;
//                      if (userServiceImpl.findAllObjects().stream().noneMatch(var -> var.getLogin().equals(user.getLogin()))) {}
        try {
            if (userDataService.findObjectEmail(user.getUserData().getEmail()) != null) {
                throw new UniqueFieldException("email", "Такой адрес уже существует");
            }
            if (userDataService.findObjectPhone(user.getUserData().getPhone()) != null) {
                throw new UniqueFieldException("phone", "Такой номер уже существует");
            }
            if (userService.findObjectLogin(user.getLogin()) != null) {
                throw new UniqueFieldException("login", "Такой логин уже существует");
            }
            userDataService.saveObject(user.getUserData());
            userService.saveObject(user);
            response.setResponseStatus(ResponseStatus.OK);
            User foundUser = userService.findObjectLogin(user.getLogin());
            response.setResponseMessage(gson.toJson(foundUser));
            newUser = foundUser;
        } catch (UniqueFieldException e) {
            if (e.getFieldName().equals("login")) {
                response.setResponseStatus(ResponseStatus.BAD_LOGIN);
                response.setResponseMessage(e.getMessage());
            } else if (e.getFieldName().equals("email")) {
                response.setResponseStatus(ResponseStatus.BAD_EMAIL);
                response.setResponseMessage(e.getMessage());
            } else if (e.getFieldName().equals("phone")) {
                response.setResponseStatus(ResponseStatus.BAD_PHONE);
                response.setResponseMessage(e.getMessage());
            }
        } catch (Exception e) {
            response.setResponseStatus(ResponseStatus.ERROR);
            response.setResponseMessage("Данные введены неверно...");
            e.printStackTrace();
        }
        return newUser;
    }
}
