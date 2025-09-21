package com.server.service;

import com.server.DAO.RatingDAO;
import com.server.schemas.Rating;

import java.util.List;

public class RatingService implements Service<Rating> {
    private final RatingDAO ratingDAO = new RatingDAO();

    @Override
    public Rating findObjectId(int id) {
        Rating rating = (Rating) ratingDAO.findById(id);
        return rating;
    }

    @Override
    public void saveObject(Rating rating) {
        ratingDAO.save(rating);
    }

    @Override
    public void deleteObject(Rating rating) {
        ratingDAO.delete(rating);
    }

    @Override
    public void updateObject(Rating rating) {
        ratingDAO.update(rating);
    }

    @Override
    public List<Rating> findAllObjects() {
        List<Rating> ratings = (List<Rating>) ratingDAO.findAll();
        return ratings;
    }

    public Rating findObjectPosterUserId(int posterId, int userId) {
        Rating rating = (Rating) ratingDAO.findByPosterAndUserId(posterId, userId);
        return rating;
    }
}
