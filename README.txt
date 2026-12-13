SETUP (NetBeans, IntelliJ also works - it is a normal Maven project)
1. Install JDK 17 or newer and PostgreSQL. In pgAdmin create TWO empty databases:
      appliance_repair          (Hibernate / code-first tables)
      appliance_repair_flyway   (Bonus 1 - Flyway migrations)
2. Replace CHANGE_ME with YOUR postgres password in:
      src/main/resources/META-INF/persistence.xml
      src/main/java/main/appliancerepair/MigrationRunner.java
   (never commit your real password)
3. Right click the project > Build with Dependencies (needs internet the first time).

RUNNING
- ApplianceRepair.java      -> Run File: creates the 9 tables if missing (hbm2ddl = update, data is kept, as in Lab 8),
                               adds the composite foreign key, then seeding.
- RequestManager.java       -> Run File AFTER seeding: Bonus 2 (update + delete demo).
- MigrationRunner.java      -> Run File: Bonus 1 (Flyway runs V1, V2, V3 on appliance_repair_flyway).

IMPORTANT
- hbm2ddl = update keeps existing data, so the seeding must not insert the same rows twice.
  For a completely fresh start: in pgAdmin run  DROP SCHEMA public CASCADE; CREATE SCHEMA public;
  (this also deletes the view / materialized view - run the DB-objects scripts again afterwards).
- Order: run ApplianceRepair (tables + seeding), THEN run the DB-objects scripts of #6 and #7 in pgAdmin on appliance_repair.
- Never run RequestManager before seeding: there is nothing to update.

FILES
- main.appliancerepair: 9 entities + 3 composite key classes (CustomerPhoneId, TechnicianSkillId, RequestPartId)
- SchemaExtras.java: adds the composite FK (appliance_id, customer_id) of service_request
- src/main/resources/db/migration: V1 schema only. #1 adds V2__db_objects.sql at the end (from #6 and #7's scripts)

SEE TASKS.txt for what #5, #6 and #7 still have to do.
