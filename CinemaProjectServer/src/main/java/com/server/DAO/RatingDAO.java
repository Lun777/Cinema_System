package com.server.DAO;

import com.server.schemas.Rating;
import com.server.sessionFactory.SessionFactoryImpl;
import jakarta.persistence.NoResultException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class RatingDAO implements DAO<Rating> {
    @Override
    public Rating findById(int id) {
        Session session = null;
        Rating rating = null;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Rating> cq = cb.createQuery(Rating.class);
            Root<Rating> root = cq.from(Rating.class);
            cq.select(root).where(cb.equal(root.get("id"), id));
            rating = session.createQuery(cq).getSingleResult();
            tx.commit();
        } catch (NoResultException e) {
            System.out.println("Рейтинг не найден");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return rating;
    }

    @Override
    public List<Rating> findAll() {
        List<Rating> ratings = (List<Rating>) SessionFactoryImpl.getSessionFactory().openSession().createQuery("from Rating").list();
        return ratings;
    }

    @Override
    public boolean save(Rating rating) {
        Session session = null;
        boolean isSaved = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.save(rating);
            tx.commit();
            session.close();
            isSaved = true;
        } catch (NoResultException e) {
            System.out.println("Не удалось добавить рейтинг");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isSaved;
    }

    @Override
    public boolean update(Rating rating) {
        Session session = null;
        boolean isUpdated = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.update(rating);
            tx.commit();
            session.close();
            isUpdated = true;
        } catch (NoResultException e) {
            System.out.println("Не удалось обновить рейтинг");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isUpdated;
    }

    @Override
    public boolean delete(Rating rating) {
        Session session = null;
        boolean isDeleted = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.delete(rating);
            tx.commit();
            isDeleted = true;
        } catch (NoResultException e) {
            System.out.println("Рейтинг не удалён");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isDeleted;
    }

    public Rating findByPosterAndUserId(int posterId, int userId) {
        Session session = null;
        Rating rating = null;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Rating> cq = cb.createQuery(Rating.class);
            Root<Rating> root = cq.from(Rating.class);
            cq.select(root).where(
                    cb.and(
                        cb.equal(root.get("poster").get("id"), posterId),
                        cb.equal(root.get("user").get("id"), userId)
                    )
            );
            rating = session.createQuery(cq).getSingleResult();
            tx.commit();
        } catch (NoResultException e) {
            System.out.println("Рейтинг не найден");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return rating;
    }
}
