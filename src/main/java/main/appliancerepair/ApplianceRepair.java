package main.appliancerepair;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class ApplianceRepair {
    public static void main(String[] args) {
        System.out.println("Creating tables in the database");

        // 1. Create the connection: Hibernate creates / updates the 9 tables (hbm2ddl.auto = update)
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("ApplianceRepair");
        try {
            // 2. The one constraint annotations cannot express (composite foreign key of service_request)
            SchemaExtras.addCompositeForeignKey(emf);

            // 3. Insert data
            // TODO (Youssef Qaddah): data seeding, Lab 8 style: one insertXxx(emf, ...) method per table
            //    (begin -> persist -> commit, rollback in catch, close in finally), at least 2 rows per table.
            //    Insert order: customer, appliance, technician, spare_part, service_request, request_part, payment.
            //    hbm2ddl = update keeps the data, so do not insert the same rows twice (check with em.find first).

            // Bonus 2 is NOT called here on purpose (it deletes rows). Run RequestManager.java on its own after seeding.
            System.out.println("Finished");
        } finally {
            // 4. Close the connection
            emf.close();
        }
    }
}
