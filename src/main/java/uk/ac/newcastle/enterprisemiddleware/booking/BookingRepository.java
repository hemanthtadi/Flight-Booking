package uk.ac.newcastle.enterprisemiddleware.booking;

import javax.enterprise.context.ApplicationScoped;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

@ApplicationScoped
public class BookingRepository {

    @PersistenceContext
    EntityManager em;

    public List<Booking> findAll() {
        return em.createQuery(
                "from Booking",
                Booking.class
        ).getResultList();
    }

    public Booking findById(Long id) {
        return em.find(Booking.class, id);
    }

    public void persist(Booking booking) {
        em.persist(booking);
    }

    public void update(Booking booking) {
        em.merge(booking);
    }
}