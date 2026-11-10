package uk.ac.newcastle.enterprisemiddleware.travelagent;

import javax.enterprise.context.ApplicationScoped;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

@ApplicationScoped
public class TravelAgentRepository {

    @PersistenceContext
    EntityManager em;

    public void persist(TravelAgentBooking booking) {
        em.persist(booking);
    }

    public TravelAgentBooking findById(Long id) {
        return em.find(TravelAgentBooking.class, id);
    }

    public List<TravelAgentBooking> findAll() {
        return em.createQuery(
                        "FROM TravelAgentBooking",
                        TravelAgentBooking.class)
                .getResultList();
    }
}