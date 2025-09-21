package com.server.service;

import com.server.DAO.UserDAO;
import com.server.schemas.User;
import com.server.rules.UniqueFieldException;
import org.hibernate.exception.ConstraintViolationException;

import java.util.List;

public class UserService implements Service<User> {
    private final UserDAO userDAO = new UserDAO();

    @Override
    public User findObjectId(int id) {
        User user = (User) userDAO.findById(id);
        return user;
    }

    @Override
    public void saveObject(User newUser) {
        try {
            userDAO.save(newUser);
        } catch (ConstraintViolationException e) {
            if (e.getMessage().contains("user_login_key")) {
                throw new UniqueFieldException("login", "Такой логин уже существует");
            }
        }
    }

    @Override
    public void deleteObject(User user) {
        userDAO.delete(user);
    }

    @Override
    public void updateObject(User user) {
        userDAO.update(user);
    }

    @Override
    public List<User> findAllObjects() {
        List<User> users = (List<User>) userDAO.findAll();
        return users;
    }

    public User findObjectLogin(String login) {
        User user = (User) userDAO.findByLogin(login);
        return user;
    }
}
