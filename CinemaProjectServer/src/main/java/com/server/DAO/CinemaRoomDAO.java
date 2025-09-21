package com.server.DAO;

import com.server.schemas.CinemaRoom;
import com.server.sessionFactory.SessionFactoryImpl;
import jakarta.persistence.NoResultException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class CinemaRoomDAO implements DAO<CinemaRoom> {
    @Override
    public CinemaRoom findById(int id) {
        Session session = null;
        CinemaRoom room = null;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<CinemaRoom> cq = cb.createQuery(CinemaRoom.class);
            Root<CinemaRoom> root = cq.from(CinemaRoom.class);
            cq.select(root).where(cb.equal(root.get("id"), id));
            room = session.createQuery(cq).getSingleResult();
            tx.commit();
        } catch (NoResultException e) {
            System.out.println("Кинозал не найден");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return room;
    }

    public CinemaRoom findByName(String name) {
        Session session = null;
        CinemaRoom room = null;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<CinemaRoom> cq = cb.createQuery(CinemaRoom.class);
            Root<CinemaRoom> root = cq.from(CinemaRoom.class);
            cq.select(root).where(cb.equal(root.get("cinemaRoomName"), name));
            room = session.createQuery(cq).getSingleResult();
            tx.commit();
        } catch (NoResultException e) {
            System.out.println("Кинозал не найден");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return room;
    }

    @Override
    public List<CinemaRoom> findAll() {
        List<CinemaRoom> rooms = (List<CinemaRoom>) SessionFactoryImpl.getSessionFactory().openSession().createQuery("from CinemaRoom").list();
        return rooms;
    }

    @Override
    public boolean save(CinemaRoom room) {
        Session session = null;
        boolean isSaved = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.save(room);
            tx.commit();
            session.close();
            isSaved = true;
        } catch (NoResultException e) {
            System.out.println("Не удалось добавить кинозал");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isSaved;
    }

    @Override
    public boolean update(CinemaRoom room) {
        Session session = null;
        boolean isUpdated = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.update(room);
            tx.commit();
            session.close();
            isUpdated = true;
        } catch (NoResultException e) {
            System.out.println("Не удалось обновить кинозал");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isUpdated;
    }

    @Override
    public boolean delete(CinemaRoom room) {
        Session session = null;
        boolean isDeleted = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.delete(room);
            tx.commit();
            isDeleted = true;
        } catch (NoResultException e) {
            System.out.println("Кинозал не удалён");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isDeleted;
    }
}
