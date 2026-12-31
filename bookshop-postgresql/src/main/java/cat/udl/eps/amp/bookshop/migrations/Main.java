package cat.udl.eps.amp.bookshop.migrations;

import cat.udl.eps.amp.bookshop.repository.Database;
import org.flywaydb.core.Flyway;

/** Applies the files of db/migration that this database does not have yet. Run it twice. */
public class Main {

    public static void main(String[] args) {
        var flyway = Flyway.configure()
                .dataSource(Database.URL, Database.USER, Database.PASSWORD)
                .schemas("migrations")                    // its own schema, as the other examples
                .load();
        var result = flyway.migrate();
        System.out.println("Applied now: " + result.migrationsExecuted);
        for (var migration : flyway.info().applied()) {
            System.out.println(migration.getVersion() + "  " + migration.getDescription()
                    + "  " + migration.getInstalledOn());
        }
    }
}
