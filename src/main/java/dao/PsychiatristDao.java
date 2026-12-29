package dao;


import entities.Psychiatrist;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.util.List;
import java.util.Optional;

public class PsychiatristDao {
    private final EntityManager em;

    public PsychiatristDao(){
        em = Database.factory().createEntityManager();
    }

    public List<Psychiatrist> findAll() {
        em.clear();
        Query query = em.createQuery("select a from Psychiatrist a");
        return query.getResultList();
    }

    public Optional<Psychiatrist> findById(Long id){
        em.clear();
        return Optional.ofNullable(em.find(Psychiatrist.class, id));
    }
}
