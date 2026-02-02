package org.example.laandrei.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.example.laandrei.model.Oferta;

import java.util.List;
import java.util.Optional;

/**
 * Repository pentru gestionarea ofertelor active.
 */
public class OfertaRepository {

    private final EntityManagerFactory emf;

    public OfertaRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }

    /**
     * Returnează toate ofertele.
     */
    public List<Oferta> findAll() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT o FROM Oferta o ORDER BY o.numeOferta", Oferta.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Returnează doar ofertele active.
     */
    public List<Oferta> findActive() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT o FROM Oferta o WHERE o.activa = true", Oferta.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Găsește ofertă după cod.
     */
    public Optional<Oferta> findByCod(String codOferta) {
        EntityManager em = emf.createEntityManager();
        try {
            Oferta oferta = em.createQuery("SELECT o FROM Oferta o WHERE o.codOferta = :cod", Oferta.class)
                    .setParameter("cod", codOferta)
                    .getSingleResult();
            return Optional.of(oferta);
        } catch (Exception e) {
            return Optional.empty();
        } finally {
            em.close();
        }
    }

    /**
     * Verifică dacă o ofertă este activă.
     */
    public boolean isOfertaActiva(String codOferta) {
        return findByCod(codOferta)
                .map(Oferta::isActiva)
                .orElse(false);
    }

    /**
     * Salvează o ofertă nouă sau actualizează una existentă.
     */
    public void save(Oferta oferta) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            if (oferta.getId() == null) {
                em.persist(oferta);
            } else {
                em.merge(oferta);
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
     * Șterge o ofertă.
     */
    public void delete(Oferta oferta) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Oferta managed = em.find(Oferta.class, oferta.getId());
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
}

