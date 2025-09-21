package com.server.service;

import java.util.List;

public interface Service<T> {
    T findObjectId(int id);
    void saveObject(T object);
    void deleteObject(T object);
    void updateObject(T object);
    List<T> findAllObjects();
}
