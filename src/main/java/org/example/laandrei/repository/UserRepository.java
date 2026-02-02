package org.example.laandrei.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.NoResultException;
import org.example.laandrei.model.Role;
import org.example.laandrei.model.User;

import java.util.List;
import java.util.Optional;

/**
 * Repository pentru gestionarea utilizatorilor (Ospătari și Manager).
 */
public class UserRepository {

    private final EntityManagerFactory emf;

    public UserRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }

    /**
     * Găsește utilizator după username și password (pentru autentificare).
     */
    public Optional<User> findByUsernameAndPassword(String username, String password) {
        EntityManager em = emf.createEntityManager();
        try {
            User user = em.createQuery(
                    "SELECT u FROM User u WHERE u.username = :username AND u.password = :password AND u.active = true",
                    User.class)
                    .setParameter("username", username)
                    .setParameter("password", password)
                    .getSingleResult();
            return Optional.of(user);
        } catch (NoResultException e) {
            return Optional.empty();
        } finally {
            em.close();
        }
    }

    /**
     * Găsește utilizator după username.
     */
    public Optional<User> findByUsername(String username) {
        EntityManager em = emf.createEntityManager();
        try {
            User user = em.createQuery("SELECT u FROM User u WHERE u.username = :username", User.class)
                    .setParameter("username", username)
                    .getSingleResult();
            return Optional.of(user);
        } catch (NoResultException e) {
            return Optional.empty();
        } finally {
            em.close();
        }
    }

    /**
     * Returnează toți utilizatorii cu un anumit rol.
     */
    public List<User> findByRole(Role role) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT u FROM User u WHERE u.role = :role AND u.active = true", User.class)
                    .setParameter("role", role)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Returnează toți utilizatorii activi.
     */
    public List<User> findAll() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT u FROM User u WHERE u.active = true ORDER BY u.fullName", User.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Salvează un utilizator nou sau actualizează unul existent.
     */
    public void save(User user) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            if (user.getId() == null) {
                em.persist(user);
            } else {
                em.merge(user);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Șterge un utilizator (CASCADE va șterge și comenzile lui).
     */
    public void delete(User user) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            User managed = em.find(User.class, user.getId());
            if (managed != null) {
                em.remove(managed);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Găsește utilizator după ID.
     */
    public Optional<User> findById(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            User user = em.find(User.class, id);
            return Optional.ofNullable(user);
        } finally {
            em.close();
        }
    }
}

