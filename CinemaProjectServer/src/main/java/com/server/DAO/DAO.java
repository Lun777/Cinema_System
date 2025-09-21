package com.server.DAO;

import java.util.List;

public interface DAO<T> {
    T findById(int id);
    List<T> findAll();
    boolean save(T object);
    boolean update(T object);
    boolean delete(T object);
}
