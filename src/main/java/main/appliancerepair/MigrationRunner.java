package main.appliancerepair;

import org.flywaydb.core.Flyway;

// Bonus 1: run this file alone (Run File) on a separate EMPTY database
public class MigrationRunner {
    public static void main(String[] args) {
        Flyway flyway = Flyway.configure()
                .dataSource("jdbc:postgresql://localhost:5432/appliance_repair_flyway",
                        "postgres", "1942007")
                .locations("classpath:db/migration")
                .load();
        var result = flyway.migrate();
        System.out.println("Migrations executed: " + result.migrationsExecuted);
    }
}
