package main.appliancerepair;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

/**
 * Things Hibernate cannot create from annotations alone.
 * Safe to run on every start: it drops the constraint if it exists, then adds it again.
 */
public class SchemaExtras {

    /**
     * service_request has a composite foreign key (appliance_id, customer_id) -> appliance(appliance_id, customer_id),
     * so a request can only point to an appliance owned by the SAME customer (Phase 1, section 4.5).
     * Hibernate only creates the simple appliance_id foreign key, so we add the composite one here.
     */
    public static void addCompositeForeignKey(EntityManagerFactory emf) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.createNativeQuery(
                    "ALTER TABLE service_request DROP CONSTRAINT IF EXISTS fk_request_appliance_customer")
                    .executeUpdate();
            em.createNativeQuery(
                    "ALTER TABLE service_request ADD CONSTRAINT fk_request_appliance_customer "
                    + "FOREIGN KEY (appliance_id, customer_id) "
                    + "REFERENCES appliance (appliance_id, customer_id) ON DELETE CASCADE")
                    .executeUpdate();
            em.getTransaction().commit();
            System.out.println("Composite foreign key (appliance_id, customer_id) is ready.");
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
