package com.server.DAO;

import com.server.schemas.Comment;
import com.server.sessionFactory.SessionFactoryImpl;
import jakarta.persistence.NoResultException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.io.IOException;
import java.util.List;

public class CommentDAO implements DAO<Comment> {
    @Override
    public Comment findById(int id) {
        Session session = null;
        Comment comment = null;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Comment> cq = cb.createQuery(Comment.class);
            Root<Comment> root = cq.from(Comment.class);
            cq.select(root).where(cb.equal(root.get("id"), id));
            comment = session.createQuery(cq).getSingleResult();
            tx.commit();
        } catch (NoResultException e) {
            System.out.println("Комментарий не найден");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return comment;
    }

    @Override
    public List<Comment> findAll() {
        List<Comment> comments = (List<Comment>) SessionFactoryImpl.getSessionFactory().openSession().createQuery("from Comment").list();
        return comments;
    }

    @Override
    public boolean save(Comment comment) {
        Session session = null;
        boolean isSaved = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.save(comment);
            tx.commit();
            session.close();
            isSaved = true;
        } catch (NoResultException e) {
            System.out.println("Не удалось оставить комментарий");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isSaved;
    }

    @Override
    public boolean update(Comment comment) {
        Session session = null;
        boolean isUpdated = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.update(comment);
            tx.commit();
            session.close();
            isUpdated = true;
        } catch (NoResultException e) {
            System.out.println("Не удалось обновить комментарий");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isUpdated;
    }

    @Override
    public boolean delete(Comment comment) {
        Session session = null;
        boolean isDeleted = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.delete(comment);
            tx.commit();
            isDeleted = true;
        } catch (NoResultException e) {
            System.out.println("Комментарий не удалён");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isDeleted;
    }
}
