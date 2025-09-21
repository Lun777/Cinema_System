package com.server.DAO;

import com.server.schemas.Poster;
import com.server.sessionFactory.SessionFactoryImpl;
import jakarta.persistence.NoResultException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class PosterDAO implements DAO<Poster> {
    @Override
    public Poster findById(int id) {
        Session session = null;
        Poster poster = null;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Poster> cq = cb.createQuery(Poster.class);
            Root<Poster> root = cq.from(Poster.class);
            cq.select(root).where(cb.equal(root.get("id"), id));
            poster = session.createQuery(cq).getSingleResult();
            tx.commit();
        } catch (NoResultException e) {
            System.out.println("Афиша не найдена");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return poster;
    }

    @Override
    public List<Poster> findAll() {
        List<Poster> posters = (List<Poster>) SessionFactoryImpl.getSessionFactory().openSession().createQuery("from Poster").list();
        return posters;
    }

    @Override
    public boolean save(Poster poster) {
        Session session = null;
        boolean isSaved = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.save(poster);
            tx.commit();
            session.close();
            isSaved = true;
        } catch (NoResultException e) {
            System.out.println("Не удалось добавить афишу");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isSaved;
    }

    @Override
    public boolean update(Poster poster) {
        Session session = null;
        boolean isUpdated = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.update(poster);
            tx.commit();
            session.close();
            isUpdated = true;
        } catch (NoResultException e) {
            System.out.println("Не удалось обновить афишу");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isUpdated;
    }

    @Override
    public boolean delete(Poster poster) {
        Session session = null;
        boolean isDeleted = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.delete(poster);
            tx.commit();
            isDeleted = true;
        } catch (NoResultException e) {
            System.out.println("Афиша не удалена");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isDeleted;
    }
}
