package com.server.DAO;

import com.server.schemas.Seance;
import com.server.sessionFactory.SessionFactoryImpl;
import jakarta.persistence.NoResultException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class SeanceDAO implements DAO<Seance> {
    @Override
    public Seance findById(int id) {
        Session session = null;
        Seance seance = null;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Seance> cq = cb.createQuery(Seance.class);
            Root<Seance> root = cq.from(Seance.class);
            cq.select(root).where(cb.equal(root.get("id"), id));
            seance = session.createQuery(cq).getSingleResult();
            tx.commit();
        } catch (NoResultException e) {
            System.out.println("Сеанс не найден");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return seance;
    }

    public boolean checkTimeIsBusy(Seance seance) {
        String hql = "SELECT COUNT(s) FROM Seance s " +
                "WHERE s.cinemaRoom.id = :cinemaRoomId " +
                "AND (:currentSeanceId IS NULL OR s.id <> :currentSeanceId) " +
                "AND (:startSeance BETWEEN s.startTime AND s.endTime " +
                "     OR :endSeance BETWEEN s.startTime AND s.endTime " +
                "     OR (s.startTime >= :startSeance AND s.endTime <= :endSeance))";

        Long count = (Long) SessionFactoryImpl.getSessionFactory().openSession().createQuery(hql)
                .setParameter("cinemaRoomId", seance.getCinemaRoom().getId())
                .setParameter("currentSeanceId", seance.getId())
                .setParameter("startSeance", seance.getStartTime())
                .setParameter("endSeance", seance.getEndTime())
                .uniqueResult();

        return count > 0;
    }

    @Override
    public List<Seance> findAll() {
        List<Seance> seances = (List<Seance>) SessionFactoryImpl.getSessionFactory().openSession().createQuery("from Seance").list();
        return seances;
    }

    @Override
    public boolean save(Seance seance) {
        Session session = null;
        boolean isSaved = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.save(seance);
            tx.commit();
            session.close();
            isSaved = true;
        } catch (NoResultException e) {
            System.out.println("Не удалось добавить сеанс");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isSaved;
    }

    @Override
    public boolean update(Seance seance) {
        Session session = null;
        boolean isUpdated = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.update(seance);
            tx.commit();
            session.close();
            isUpdated = true;
        } catch (NoResultException e) {
            System.out.println("Не удалось обновить сеанс");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isUpdated;
    }

    @Override
    public boolean delete(Seance seance) {
        Session session = null;
        boolean isDeleted = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.delete(seance);
            tx.commit();
            isDeleted = true;
        } catch (NoResultException e) {
            System.out.println("Сеанс не удалён");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isDeleted;
    }
}
