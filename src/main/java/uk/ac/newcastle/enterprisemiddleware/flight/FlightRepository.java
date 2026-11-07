package uk.ac.newcastle.enterprisemiddleware.flight;

import javax.enterprise.context.ApplicationScoped;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

@ApplicationScoped
public class FlightRepository {

    @PersistenceContext
    EntityManager em;

    public List<Flight> findAll() {
        return em.createQuery(
                "from Flight",
                Flight.class
        ).getResultList();
    }

    public Flight findById(Long id) {
        return em.find(Flight.class, id);
    }

    public void persist(Flight flight) {
        em.persist(flight);
    }

    public void delete(Flight flight) {
        em.remove(em.contains(flight) ? flight : em.merge(flight));
    }
}