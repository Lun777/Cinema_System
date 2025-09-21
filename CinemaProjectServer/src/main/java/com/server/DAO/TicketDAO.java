package com.server.DAO;

import com.server.schemas.Ticket;
import com.server.sessionFactory.SessionFactoryImpl;
import jakarta.persistence.NoResultException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class TicketDAO implements DAO<Ticket> {
    @Override
    public Ticket findById(int id) {
        Session session = null;
        Ticket ticket = null;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Ticket> cq = cb.createQuery(Ticket.class);
            Root<Ticket> root = cq.from(Ticket.class);
            cq.select(root).where(cb.equal(root.get("id"), id));
            ticket = session.createQuery(cq).getSingleResult();
            tx.commit();
        } catch (NoResultException e) {
            System.out.println("Билет не найден");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return ticket;
    }

    @Override
    public List<Ticket> findAll() {
        List<Ticket> tickets = (List<Ticket>) SessionFactoryImpl.getSessionFactory().openSession().createQuery("from Ticket").list();
        return tickets;
    }

    public List<Ticket> findBySeanceAndUserId(int seanceId, int userId) {
        Session session = null;
        List<Ticket> tickets = null;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Ticket> cq = cb.createQuery(Ticket.class);
            Root<Ticket> root = cq.from(Ticket.class);
            cq.select(root).where(
                    cb.and(
                            cb.equal(root.get("seance").get("id"), seanceId),
                            cb.equal(root.get("user").get("id"), userId)
                    )
            );
            tickets = session.createQuery(cq).list();
            tx.commit();
        } catch (NoResultException e) {
            System.out.println("Бронь не найдена");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return tickets;
    }

    public Ticket findBySeanceAndSeatId(int seanceId, int seatId) {
        Session session = null;
        Ticket ticket = null;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Ticket> cq = cb.createQuery(Ticket.class);
            Root<Ticket> root = cq.from(Ticket.class);
            cq.select(root).where(
                    cb.and(
                            cb.equal(root.get("seance").get("id"), seanceId),
                            cb.equal(root.get("seat").get("id"), seatId)
                    )
            );
            ticket = session.createQuery(cq).getSingleResult();
            tx.commit();
        } catch (NoResultException e) {
            System.out.println("Бронь не найдена");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return ticket;
    }

    @Override
    public boolean save(Ticket ticket) {
        Session session = null;
        boolean isSaved = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.save(ticket);
            tx.commit();
            session.close();
            isSaved = true;
        } catch (NoResultException e) {
            System.out.println("Не удалось добавить билет");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isSaved;
    }

    @Override
    public boolean update(Ticket ticket) {
        Session session = null;
        boolean isUpdated = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.update(ticket);
            tx.commit();
            session.close();
            isUpdated = true;
        } catch (NoResultException e) {
            System.out.println("Не удалось изменить билет");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isUpdated;
    }

    @Override
    public boolean delete(Ticket ticket) {
        Session session = null;
        boolean isDeleted = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.delete(ticket);
            tx.commit();
            isDeleted = true;
        } catch (NoResultException e) {
            System.out.println("Билет не удалён");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isDeleted;
    }
}
