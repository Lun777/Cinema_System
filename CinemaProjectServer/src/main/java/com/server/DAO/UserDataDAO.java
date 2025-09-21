package com.server.DAO;

import com.server.schemas.UserData;
import com.server.sessionFactory.SessionFactoryImpl;
import jakarta.persistence.NoResultException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class UserDataDAO implements DAO<UserData> {
    @Override
    public UserData findById(int id) {
        Session session = null;
        UserData userData = null;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<UserData> cq = cb.createQuery(UserData.class);
            Root<UserData> root = cq.from(UserData.class);
            cq.select(root).where(cb.equal(root.get("id"), id));
            userData = session.createQuery(cq).getSingleResult();
            tx.commit();
        } catch (NoResultException e) {
            System.out.println("Данные пользователя не найдены");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return userData;
    }

    @Override
    public List<UserData> findAll() {
        List<UserData> userDatas = (List<UserData>) SessionFactoryImpl.getSessionFactory().openSession().createQuery("from UserData").list();
        return userDatas;
    }

    @Override
    public boolean save(UserData userData) {
        Session session = null;
        boolean isSaved = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.save(userData);
            tx.commit();
            session.close();
            isSaved = true;
        } catch (NoResultException e) {
            System.out.println("Не удалось добавить данные пользователя");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isSaved;
    }

    @Override
    public boolean update(UserData userData) {
        Session session = null;
        boolean isUpdated = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.update(userData);
            tx.commit();
            session.close();
            isUpdated = true;
        } catch (NoResultException e) {
            System.out.println("Не удалось обновить данные пользователя");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isUpdated;
    }

    @Override
    public boolean delete(UserData userData) {
        Session session = null;
        boolean isDeleted = false;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            session.delete(userData);
            tx.commit();
            isDeleted = true;
        } catch (NoResultException e) {
            System.out.println("Данные пользователя не удалены");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return isDeleted;
    }

    public UserData findByEmail(String email) {
        Session session = null;
        UserData userData = null;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<UserData> cq = cb.createQuery(UserData.class);
            Root<UserData> root = cq.from(UserData.class);
            cq.select(root).where(cb.equal(root.get("email"), email));
            userData = session.createQuery(cq).getSingleResult();
            tx.commit();
        } catch (NoResultException e) {
            System.out.println("Данные пользователя не найдены");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return userData;
    }

    public UserData findByPhone(String phone) {
        Session session = null;
        UserData userData = null;
        try {
            session = SessionFactoryImpl.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<UserData> cq = cb.createQuery(UserData.class);
            Root<UserData> root = cq.from(UserData.class);
            cq.select(root).where(cb.equal(root.get("phone"), phone));
            userData = session.createQuery(cq).getSingleResult();
            tx.commit();
        } catch (NoResultException e) {
            System.out.println("Данные пользователя не найдены");
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return userData;
    }
}
