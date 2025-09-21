package com.server.DAO;

import com.server.schemas.Genre;
import com.server.sessionFactory.SessionFactoryImpl;
import jakarta.persistence.NoResultException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class GenreDAO implements DAO<Genre> {
    @Override
    public Genre findById(int id) {
        Session session = null;
        Genre genre = null;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Genre> cq = cb.createQuery(Genre.class);
            Root<Genre> root = cq.from(Genre.class);
            cq.select(root).where(cb.equal(root.get("id"), id));
            genre = session.createQuery(cq).getSingleResult();
            tx.commit();
        } catch (NoResultException e) {
            System.out.println("Жанр не найден");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return genre;
    }

    public Genre findByName(String name) {
        Session session = null;
        Genre genre = null;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Genre> cq = cb.createQuery(Genre.class);
            Root<Genre> root = cq.from(Genre.class);
            cq.select(root).where(cb.equal(root.get("genreName"), name));
            genre = session.createQuery(cq).getSingleResult();
            tx.commit();
        } catch (NoResultException e) {
            System.out.println("Жанр не найден");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return genre;
    }

    @Override
    public List<Genre> findAll() {
        List<Genre> genres = (List<Genre>) SessionFactoryImpl.getSessionFactory().openSession().createQuery("from Genre").list();
        return genres;
    }

    @Override
    public boolean save(Genre genre) {
        Session session = null;
        boolean isSaved = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.save(genre);
            tx.commit();
            session.close();
            isSaved = true;
        } catch (NoResultException e) {
            System.out.println("Не удалось добавить жанр");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isSaved;
    }

    @Override
    public boolean update(Genre genre) {
        Session session = null;
        boolean isUpdated = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.update(genre);
            tx.commit();
            session.close();
            isUpdated = true;
        } catch (NoResultException e) {
            System.out.println("Не удалось обновить жанр");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isUpdated;
    }

    @Override
    public boolean delete(Genre genre) {
        Session session = null;
        boolean isDeleted = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.delete(genre);
            tx.commit();
            isDeleted = true;
        } catch (NoResultException e) {
            System.out.println("Жанр не удалён");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isDeleted;
    }
}
