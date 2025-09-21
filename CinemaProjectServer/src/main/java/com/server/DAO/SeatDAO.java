package com.server.DAO;

import com.server.schemas.Seat;
import com.server.sessionFactory.SessionFactoryImpl;
import jakarta.persistence.NoResultException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class SeatDAO implements DAO<Seat> {
    @Override
    public Seat findById(int id) {
        Session session = null;
        Seat seat = null;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Seat> cq = cb.createQuery(Seat.class);
            Root<Seat> root = cq.from(Seat.class);
            cq.select(root).where(cb.equal(root.get("id"), id));
            seat = session.createQuery(cq).getSingleResult();
            tx.commit();
        } catch (NoResultException e) {
            System.out.println("Место не найдено");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return seat;
    }

    @Override
    public List<Seat> findAll() {
        List<Seat> seats = (List<Seat>) SessionFactoryImpl.getSessionFactory().openSession().createQuery("from Seat").list();
        return seats;
    }

    @Override
    public boolean save(Seat seat) {
        Session session = null;
        boolean isSaved = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.save(seat);
            tx.commit();
            session.close();
            isSaved = true;
        } catch (NoResultException e) {
            System.out.println("Не удалось добавить место");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isSaved;
    }

    @Override
    public boolean update(Seat seat) {
        Session session = null;
        boolean isUpdated = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.update(seat);
            tx.commit();
            session.close();
            isUpdated = true;
        } catch (NoResultException e) {
            System.out.println("Не удалось изменить место");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isUpdated;
    }

    @Override
    public boolean delete(Seat seat) {
        Session session = null;
        boolean isDeleted = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.delete(seat);
            tx.commit();
            isDeleted = true;
        } catch (NoResultException e) {
            System.out.println("Место не удалено");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isDeleted;
    }
}
