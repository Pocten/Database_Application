package dao;

import entities.Psychiatrist;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

/**
 * One connection factory for the whole application.
 * Without settings the data is kept in an embedded H2 database in the home folder.
 * PostgreSQL: set DB_URL, DB_USER and DB_PASSWORD.
 */
public final class Database {

    private static EntityManagerFactory factory;

    private Database() {
    }

    public static synchronized EntityManagerFactory factory() {
        if (factory == null) {
            factory = Persistence.createEntityManagerFactory("pu", settings());
            addDemoPsychiatrists(factory);
        }
        return factory;
    }

    private static Map<String, String> settings() {
        String url = setting("db.url", "DB_URL",
                "jdbc:h2:file:" + System.getProperty("user.home") + "/.psychiatric-hospital/db");
        boolean embedded = url.startsWith("jdbc:h2:");
        Map<String, String> settings = new HashMap<>();
        // without this EclipseLink does not recognise H2 and writes tables it cannot read
        settings.put("eclipselink.target-database", embedded ? "org.eclipse.persistence.platform.database.H2Platform" : "PostgreSQL");
        settings.put("jakarta.persistence.jdbc.driver", embedded ? "org.h2.Driver" : "org.postgresql.Driver");
        // EclipseLink still writes "IDENTITY NOT NULL", which H2 accepts only in its legacy mode
        settings.put("jakarta.persistence.jdbc.url", embedded && !url.contains("MODE=") ? url + ";MODE=LEGACY" : url);
        settings.put("jakarta.persistence.jdbc.user", setting("db.user", "DB_USER", "sa"));
        settings.put("jakarta.persistence.jdbc.password", setting("db.password", "DB_PASSWORD", ""));
        return settings;
    }

    private static String setting(String property, String variable, String fallback) {
        String value = System.getProperty(property, System.getenv(variable));
        return value == null || value.isBlank() ? fallback : value;
    }

    /** The window has no form for adding psychiatrists, so an empty database gets a few. */
    private static void addDemoPsychiatrists(EntityManagerFactory factory) {
        try (EntityManager em = factory.createEntityManager()) {
            Long count = em.createQuery("select count(a) from Psychiatrist a", Long.class).getSingleResult();
            if (count > 0) {
                return;
            }
            em.getTransaction().begin();
            em.persist(new Psychiatrist("Jan", "Novak"));
            em.persist(new Psychiatrist("Eva", "Svobodova"));
            em.persist(new Psychiatrist("Petr", "Dvorak"));
            em.getTransaction().commit();
        }
    }
}
