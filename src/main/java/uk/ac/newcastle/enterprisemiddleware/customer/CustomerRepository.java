package uk.ac.newcastle.enterprisemiddleware.customer;

import javax.enterprise.context.ApplicationScoped;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

@ApplicationScoped
public class CustomerRepository {

    @PersistenceContext
    EntityManager em;

    public List<Customer> findAll() {
        return em.createQuery(
                "from Customer",
                Customer.class
        ).getResultList();
    }

    public Customer findById(Long id) {
        return em.find(Customer.class, id);
    }

    public void persist(Customer customer) {
        em.persist(customer);
    }

    public void delete(Customer customer) {
        em.remove(em.contains(customer) ? customer : em.merge(customer));
    }
}