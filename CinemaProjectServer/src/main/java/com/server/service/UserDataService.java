package com.server.service;

import com.server.DAO.UserDataDAO;
import com.server.schemas.UserData;
import com.server.rules.UniqueFieldException;
import org.hibernate.exception.ConstraintViolationException;

import java.util.List;

public class UserDataService implements Service<UserData> {
    private final UserDataDAO userDataDAO = new UserDataDAO();

    @Override
    public UserData findObjectId(int id) {
        UserData userData = (UserData) userDataDAO.findById(id);
        return userData;
    }

    @Override
    public void saveObject(UserData userData) {
        try {
            userDataDAO.save(userData);
        } catch (ConstraintViolationException e) {
            if (e.getMessage().contains("user_data_email_key")) {
                throw new UniqueFieldException("email", "Электронная почта уже существует");
            } else if (e.getMessage().contains("user_data_phone_key")) {
                throw new UniqueFieldException("phone", "Такой номер телефона уже существует");
            }
        }
    }

    @Override
    public void deleteObject(UserData userData) {
        userDataDAO.delete(userData);
    }

    @Override
    public void updateObject(UserData userData) {
        userDataDAO.update(userData);
    }

    @Override
    public List<UserData> findAllObjects() {
        List<UserData> userDataList = userDataDAO.findAll();
        return userDataList;
    }

    public UserData findObjectEmail(String email) {
        UserData userData = (UserData) userDataDAO.findByEmail(email);
        return userData;
    }

    public UserData findObjectPhone(String phone) {
        UserData userData = (UserData) userDataDAO.findByPhone(phone);
        return userData;
    }
}
