package com.server.sessionFactory;

import com.server.schemas.*;
import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;

public class SessionFactoryImpl {
    private static SessionFactory sessionFactory;

    public SessionFactoryImpl() {}

    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            try {
                Configuration configuration = new Configuration().configure();
                configuration.addAnnotatedClass(CinemaRoom.class);
                configuration.addAnnotatedClass(Comment.class);
                configuration.addAnnotatedClass(Genre.class);
                configuration.addAnnotatedClass(Movie.class);
                configuration.addAnnotatedClass(Poster.class);
                configuration.addAnnotatedClass(Rating.class);
                configuration.addAnnotatedClass(Seat.class);
                configuration.addAnnotatedClass(SeatReservation.class);
                configuration.addAnnotatedClass(Seance.class);
                configuration.addAnnotatedClass(Ticket.class);
                configuration.addAnnotatedClass(User.class);
                configuration.addAnnotatedClass(UserData.class);
                StandardServiceRegistryBuilder builder = new StandardServiceRegistryBuilder().applySettings(configuration.getProperties());
                sessionFactory = configuration.buildSessionFactory(builder.build());

            } catch (Exception e) {
                System.out.println("Исключение!" + e);
            }
        }
        return sessionFactory;
    }
}
