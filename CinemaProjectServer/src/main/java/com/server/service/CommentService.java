package com.server.service;

import com.server.DAO.CommentDAO;
import com.server.DAO.DAO;
import com.server.schemas.Comment;

import java.util.List;

public class CommentService implements Service<Comment> {
    private final DAO commentDAO = new CommentDAO();

    @Override
    public Comment findObjectId(int id) {
        Comment comment = (Comment) commentDAO.findById(id);
        return comment;
    }

    @Override
    public void saveObject(Comment comment) {
        commentDAO.save(comment);
    }

    @Override
    public void deleteObject(Comment comment) {
        commentDAO.delete(comment);
    }

    @Override
    public void updateObject(Comment comment) {
        commentDAO.update(comment);
    }

    @Override
    public List<Comment> findAllObjects() {
        List<Comment> comments = (List<Comment>) commentDAO.findAll();
        return comments;
    }
}
