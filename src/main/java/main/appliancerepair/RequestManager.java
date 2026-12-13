package main.appliancerepair;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Bonus Task 2: update and delete existing records using EntityManager.
 *
 * Every method opens its own EntityManager, runs inside one transaction and rolls back on error.
 * Run this file alone (Run File) AFTER the database has been created and seeded: it connects with
 * hbm2ddl = none, so it never drops or recreates the tables.
 */
public class RequestManager {

    private static final Set<String> STATUSES =
            Set.of("Pending", "Assigned", "In Progress", "Completed", "Cancelled");

    private final EntityManagerFactory emf;

    public RequestManager(EntityManagerFactory emf) {
        this.emf = emf;
    }

    // ------------------------------------------------------------------ UPDATE

    /** Changes the status of a service request. A request marked Completed gets a completion date. */
    public boolean updateRequestStatus(Integer requestId, String newStatus) {
        if (!STATUSES.contains(newStatus)) {
            throw new IllegalArgumentException("Invalid status: " + newStatus);
        }
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            ServiceRequest request = em.find(ServiceRequest.class, requestId);
            if (request == null) {
                em.getTransaction().rollback();
                return false;
            }
            request.setStatus(newStatus);
            if ("Completed".equals(newStatus) && request.getCompletionDate() == null) {
                LocalDate today = LocalDate.now();
                // the table requires completion_date >= request_date
                request.setCompletionDate(today.isBefore(request.getRequestDate()) ? request.getRequestDate() : today);
            }
            em.getTransaction().commit();
            return true;
        } catch (RuntimeException e) {
            rollback(em);
            throw e;
        } finally {
            em.close();
        }
    }

    /** Changes the salary of a technician. */
    public boolean updateTechnicianSalary(Integer technicianId, BigDecimal newSalary) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Technician technician = em.find(Technician.class, technicianId);
            if (technician == null) {
                em.getTransaction().rollback();
                return false;
            }
            technician.setSalary(newSalary);
            em.getTransaction().commit();
            return true;
        } catch (RuntimeException e) {
            rollback(em);
            throw e;
        } finally {
            em.close();
        }
    }

    /** Changes the unit price of a spare part (old requests keep their own unit_price_at_time). */
    public boolean updateSparePartPrice(Integer partId, BigDecimal newPrice) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            SparePart part = em.find(SparePart.class, partId);
            if (part == null) {
                em.getTransaction().rollback();
                return false;
            }
            part.setUnitPrice(newPrice);
            em.getTransaction().commit();
            return true;
        } catch (RuntimeException e) {
            rollback(em);
            throw e;
        } finally {
            em.close();
        }
    }

    // ------------------------------------------------------------------ DELETE

    /** Deletes a service request. Its parts list and payment are removed by ON DELETE CASCADE. */
    public boolean deleteRequest(Integer requestId) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            ServiceRequest request = em.find(ServiceRequest.class, requestId);
            if (request == null) {
                em.getTransaction().rollback();
                return false;
            }
            em.remove(request);
            em.getTransaction().commit();
            return true;
        } catch (RuntimeException e) {
            rollback(em);
            throw e;
        } finally {
            em.close();
        }
    }

    /** Deletes a customer. Phones, appliances and requests are removed by ON DELETE CASCADE. */
    public boolean deleteCustomer(Integer customerId) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Customer customer = em.find(Customer.class, customerId);
            if (customer == null) {
                em.getTransaction().rollback();
                return false;
            }
            em.remove(customer);
            em.getTransaction().commit();
            return true;
        } catch (RuntimeException e) {
            rollback(em);
            throw e;
        } finally {
            em.close();
        }
    }

    private static void rollback(EntityManager em) {
        if (em.getTransaction().isActive()) {
            em.getTransaction().rollback();
        }
    }

    // -------------------------------------------------------------------- DEMO

    /** Runs every operation once and prints before/after values (use the console output as the screenshot). */
    public void runDemo() {
        EntityManager em = emf.createEntityManager();
        try {
            Integer requestId = firstId(em, "SELECT MIN(r.requestId) FROM ServiceRequest r");
            Integer technicianId = firstId(em, "SELECT MIN(t.technicianId) FROM Technician t");
            Integer partId = firstId(em, "SELECT MIN(p.partId) FROM SparePart p");
            Integer lastRequestId = firstId(em, "SELECT MAX(r.requestId) FROM ServiceRequest r");
            Integer lastCustomerId = firstId(em, "SELECT MAX(c.customerId) FROM Customer c");
            if (requestId == null || technicianId == null || partId == null) {
                System.out.println("No data found. Run the data seeding first.");
                return;
            }

            System.out.println("=== UPDATE ===");
            ServiceRequest r = em.find(ServiceRequest.class, requestId);
            System.out.println("Request " + requestId + " status BEFORE: " + r.getStatus());
            System.out.println("updateRequestStatus -> " + updateRequestStatus(requestId, "Cancelled"));
            em.clear();
            System.out.println("Request " + requestId + " status AFTER : " + em.find(ServiceRequest.class, requestId).getStatus());

            Technician t = em.find(Technician.class, technicianId);
            System.out.println("Technician " + technicianId + " salary BEFORE: " + t.getSalary());
            System.out.println("updateTechnicianSalary -> " + updateTechnicianSalary(technicianId, t.getSalary().add(new BigDecimal("500.00"))));
            em.clear();
            System.out.println("Technician " + technicianId + " salary AFTER : " + em.find(Technician.class, technicianId).getSalary());

            SparePart p = em.find(SparePart.class, partId);
            System.out.println("Part " + partId + " price BEFORE: " + p.getUnitPrice());
            System.out.println("updateSparePartPrice -> " + updateSparePartPrice(partId, p.getUnitPrice().add(new BigDecimal("10.00"))));
            em.clear();
            System.out.println("Part " + partId + " price AFTER : " + em.find(SparePart.class, partId).getUnitPrice());

            System.out.println("=== DELETE ===");
            System.out.println("Requests BEFORE: " + count(em, "ServiceRequest"));
            System.out.println("deleteRequest(" + lastRequestId + ") -> " + deleteRequest(lastRequestId));
            em.clear();
            System.out.println("Requests AFTER : " + count(em, "ServiceRequest"));

            System.out.println("Customers BEFORE: " + count(em, "Customer"));
            System.out.println("deleteCustomer(" + lastCustomerId + ") -> " + deleteCustomer(lastCustomerId));
            em.clear();
            System.out.println("Customers AFTER : " + count(em, "Customer"));
        } finally {
            em.close();
        }
    }

    private static Integer firstId(EntityManager em, String jpql) {
        List<Integer> result = em.createQuery(jpql, Integer.class).getResultList();
        return result.isEmpty() ? null : result.get(0);
    }

    private static long count(EntityManager em, String entity) {
        return em.createQuery("SELECT COUNT(e) FROM " + entity + " e", Long.class).getSingleResult();
    }

    public static void main(String[] args) {
        // "none" = do not touch the existing tables or data
        EntityManagerFactory emf = Persistence.createEntityManagerFactory(
                "ApplianceRepair", Map.of("hibernate.hbm2ddl.auto", "none"));
        try {
            new RequestManager(emf).runDemo();
        } finally {
            emf.close();
        }
    }
}
