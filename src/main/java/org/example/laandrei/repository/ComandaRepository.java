package org.example.laandrei.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.example.laandrei.model.Comanda;
import org.example.laandrei.model.StatusComanda;
import org.example.laandrei.model.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository pentru gestionarea comenzilor.
 */
public class ComandaRepository {

    private final EntityManagerFactory emf;

    public ComandaRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }

    /**
     * Returnează toate comenzile.
     */
    public List<Comanda> findAll() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT c FROM Comanda c ORDER BY c.dataComanda DESC", Comanda.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Găsește comandă după ID.
     */
    public Optional<Comanda> findById(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            Comanda comanda = em.find(Comanda.class, id);
            return Optional.ofNullable(comanda);
        } finally {
            em.close();
        }
    }

    /**
     * Returnează comenzile unui utilizator specific.
     */
    public List<Comanda> findByUser(User user) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT c FROM Comanda c WHERE c.user = :user ORDER BY c.dataComanda DESC", Comanda.class)
                    .setParameter("user", user)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Returnează comenzile cu un anumit status.
     */
    public List<Comanda> findByStatus(StatusComanda status) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT c FROM Comanda c WHERE c.status = :status ORDER BY c.dataComanda DESC", Comanda.class)
                    .setParameter("status", status)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Returnează comenzile dintr-un interval de timp.
     */
    public List<Comanda> findByDateRange(LocalDateTime start, LocalDateTime end) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                    "SELECT c FROM Comanda c WHERE c.dataComanda BETWEEN :start AND :end ORDER BY c.dataComanda DESC",
                    Comanda.class)
                    .setParameter("start", start)
                    .setParameter("end", end)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Salvează o comandă nouă sau actualizează una existentă.
     */
    public void save(Comanda comanda) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            if (comanda.getId() == null) {
                em.persist(comanda);
            } else {
                em.merge(comanda);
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
     * Șterge o comandă.
     */
    public void delete(Comanda comanda) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Comanda managed = em.find(Comanda.class, comanda.getId());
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
     * Calculează totalul încasărilor pentru un utilizator.
     */
    public double getTotalIncasariByUser(User user) {
        EntityManager em = emf.createEntityManager();
        try {
            Double total = em.createQuery(
                    "SELECT SUM(c.total) FROM Comanda c WHERE c.user = :user AND c.status = :status",
                    Double.class)
                    .setParameter("user", user)
                    .setParameter("status", StatusComanda.PLATITA)
                    .getSingleResult();
            return total != null ? total : 0.0;
        } finally {
            em.close();
        }
    }

    /**
     * Calculează totalul încasărilor pentru tot restaurantul.
     */
    public double getTotalIncasari() {
        EntityManager em = emf.createEntityManager();
        try {
            Double total = em.createQuery(
                    "SELECT SUM(c.total) FROM Comanda c WHERE c.status = :status",
                    Double.class)
                    .setParameter("status", StatusComanda.PLATITA)
                    .getSingleResult();
            return total != null ? total : 0.0;
        } finally {
            em.close();
        }
    }
}

