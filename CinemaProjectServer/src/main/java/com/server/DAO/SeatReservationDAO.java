package com.server.DAO;

import com.server.schemas.SeatReservation;
import com.server.sessionFactory.SessionFactoryImpl;
import jakarta.persistence.NoResultException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class SeatReservationDAO implements DAO<SeatReservation> {
    @Override
    public SeatReservation findById(int id) {
        Session session = null;
        SeatReservation reservation = null;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<SeatReservation> cq = cb.createQuery(SeatReservation.class);
            Root<SeatReservation> root = cq.from(SeatReservation.class);
            cq.select(root).where(cb.equal(root.get("id"), id));
            reservation = session.createQuery(cq).getSingleResult();
            tx.commit();
        } catch (NoResultException e) {
            System.out.println("Бронь не найдена");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return reservation;
    }

    public SeatReservation findBySeanceAndSeatId(int seanceId, int seatId) {
        Session session = null;
        SeatReservation reservation = null;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<SeatReservation> cq = cb.createQuery(SeatReservation.class);
            Root<SeatReservation> root = cq.from(SeatReservation.class);
            cq.select(root).where(
                    cb.and(
                            cb.equal(root.get("seance").get("id"), seanceId),
                            cb.equal(root.get("seat").get("id"), seatId)
                    )
            );
            List<SeatReservation> reservations = session.createQuery(cq).list();
            reservation = session.createQuery(cq).getSingleResult();
            tx.commit();
        } catch (NoResultException e) {
            System.out.println("Бронь не найдена");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return reservation;
    }

    public List<SeatReservation> findBySeanceAndUserId(int seanceId, int userId) {
        Session session = null;
        List<SeatReservation> reservations = null;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<SeatReservation> cq = cb.createQuery(SeatReservation.class);
            Root<SeatReservation> root = cq.from(SeatReservation.class);
            cq.select(root).where(
                    cb.and(
                            cb.equal(root.get("seance").get("id"), seanceId),
                            cb.equal(root.get("user").get("id"), userId)
                    )
            );
            reservations = session.createQuery(cq).list();
            tx.commit();
        } catch (NoResultException e) {
            System.out.println("Бронь не найдена");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return reservations;
    }

    @Override
    public List<SeatReservation> findAll() {
        List<SeatReservation> reservations = (List<SeatReservation>) SessionFactoryImpl.getSessionFactory().openSession().createQuery("from SeatReservation").list();
        return reservations;
    }

    @Override
    public boolean save(SeatReservation reservation) {
        Session session = null;
        boolean isSaved = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.save(reservation);
            tx.commit();
            session.close();
            isSaved = true;
        } catch (NoResultException e) {
            System.out.println("Не удалось добавить бронь");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isSaved;
    }

    @Override
    public boolean update(SeatReservation reservation) {
        Session session = null;
        boolean isUpdated = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.update(reservation);
            tx.commit();
            session.close();
            isUpdated = true;
        } catch (NoResultException e) {
            System.out.println("Не удалось изменить бронь");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isUpdated;
    }

    @Override
    public boolean delete(SeatReservation reservation) {
        Session session = null;
        boolean isDeleted = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.delete(reservation);
            tx.commit();
            isDeleted = true;
        } catch (NoResultException e) {
            System.out.println("Бронь не удалена");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isDeleted;
    }
}
