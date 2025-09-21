package com.server.utility.cases;

import com.google.gson.Gson;
import com.server.enums.ResponseStatus;
import com.server.schemas.User;
import com.server.service.UserService;
import com.server.utility.PasswordHasher;
import com.server.utility.Request;
import com.server.utility.Response;

public class Login {
    public User auth(Gson gson, Request request, Response response, UserService userService) {
        User user = gson.fromJson(request.getRequestMessage(), User.class);
        User foundUser = null;
        try {
            foundUser = userService.findObjectLogin(user.getLogin());
        } catch (Exception e) {
            response.setResponseStatus(ResponseStatus.ERROR);
            response.setResponseMessage("Данные введены неверно...");
            e.printStackTrace();
        }
        if (foundUser != null) {
            if (foundUser.isBlocked()) {
                response.setResponseStatus(ResponseStatus.USER_BLOCKED);
                response.setResponseMessage("Пользователь заблокирован");
                foundUser = null;
                return foundUser;
            }
            if (PasswordHasher.checkPassword(user.getPassword(), foundUser.getPassword())) {
                response.setResponseStatus(ResponseStatus.OK);
                response.setResponseMessage(gson.toJson(foundUser));
                System.out.println(foundUser);
            } else {
                response.setResponseStatus(ResponseStatus.BAD_PASSWORD);
                response.setResponseMessage("Неправильный пароль");
                foundUser = null;
            }
        } else {
            response.setResponseStatus(ResponseStatus.BAD_LOGIN);
            response.setResponseMessage("Несуществующий логин");
            foundUser = null;
        }
        return foundUser;
    }
}
