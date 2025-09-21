package com.server.DAO;

import com.server.schemas.User;
import com.server.sessionFactory.SessionFactoryImpl;
import jakarta.persistence.NoResultException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class UserDAO implements DAO<User> {
    @Override
    public User findById(int id) {
        Session session = null;
        User user = null;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<User> cq = cb.createQuery(User.class);
            Root<User> root = cq.from(User.class);
            cq.select(root).where(cb.equal(root.get("id"), id));
            user = session.createQuery(cq).getSingleResult();
            tx.commit();
        } catch (NoResultException e) {
            System.out.println("Пользователь не найден");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return user;
    }

    @Override
    public List<User> findAll() {
        List<User> users = (List<User>) SessionFactoryImpl.getSessionFactory().openSession().createQuery("from User").list();
        return users;
    }

    @Override
    public boolean save(User user) {
        Session session = null;
        boolean isSaved = false;
        Transaction tx = null;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            tx = session.beginTransaction();
            session.save(user);
            tx.commit();
            session.close();
            isSaved = true;
        } catch (NoResultException e) {
            if (tx != null) {
                tx.rollback();
            }
            System.out.println("Не удалось добавить пользователя");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isSaved;
    }

    @Override
    public boolean update(User user) {
        Session session = null;
        boolean isUpdated = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.update(user);
            tx.commit();
            session.close();
            isUpdated = true;
        } catch (NoResultException e) {
            System.out.println("Не удалось обновить пользователя");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isUpdated;
    }

    @Override
    public boolean delete(User user) {
        Session session = null;
        boolean isDeleted = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.delete(user);
            tx.commit();
            isDeleted = true;
        } catch (NoResultException e) {
            System.out.println("Пользователь не удалён");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isDeleted;
    }

    public User findByLogin(String login) {
        Session session = null;
        User user = null;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<User> cq = cb.createQuery(User.class);
            Root<User> root = cq.from(User.class);
            cq.select(root).where(cb.equal(root.get("login"), login));
            user = session.createQuery(cq).getSingleResult();
            tx.commit();
        } catch (NoResultException e) {
            System.out.println("Пользователь не найден");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return user;
    }
}
