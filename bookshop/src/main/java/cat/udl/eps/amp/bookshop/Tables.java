package cat.udl.eps.amp.bookshop;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Persistence;
import org.hibernate.resource.jdbc.spi.StatementInspector;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Shows the tables that JPA creates from the classes, and the SQL of a polymorphic query. */
public class Tables {

    public static void main(String[] args) {
        for (String unit : List.of("associations", "single-table", "joined", "table-per-class")) {
            System.out.println("\n== " + unit);
            try (var factory = Persistence.createEntityManagerFactory(unit);
                 var em = factory.createEntityManager()) {
                columnsByTable(em).forEach((table, columns) ->
                        System.out.println(table + "(" + String.join(", ", columns) + ")"));
            }
        }
        for (String unit : List.of("single-table", "joined", "table-per-class")) {
            System.out.println("\n== " + unit + ": SELECT i FROM Item i");
            try (var factory = Persistence.createEntityManagerFactory(unit,
                    Map.of("hibernate.session_factory.statement_inspector", (StatementInspector) Tables::show));
                 var em = factory.createEntityManager()) {
                em.createQuery("SELECT i FROM Item i", Object.class).getResultList();
            }
        }
    }

    /** From each table to its columns; "?" marks the ones that accept NULL. */
    public static TreeMap<String, List<String>> columnsByTable(EntityManager em) {
        List<?> rows = em.createNativeQuery("""
                SELECT table_name, column_name, is_nullable FROM information_schema.columns
                WHERE table_schema = 'PUBLIC'
                  AND table_name NOT LIKE 'HT%'      -- auxiliary tables of Hibernate
                ORDER BY table_name, column_name
                """).getResultList();
        var tables = new TreeMap<String, List<String>>();
        for (Object item : rows) {
            var row = (Object[]) item;
            String column = row[1].toString().toLowerCase() + (row[2].equals("YES") ? "?" : "");
            tables.computeIfAbsent(row[0].toString().toLowerCase(), t -> new ArrayList<>()).add(column);
        }
        return tables;
    }

    /** Hibernate calls it before each statement: it shows the queries, but not the DDL. */
    private static String show(String sql) {
        if (sql.startsWith("select")) System.out.println(sql);
        return sql;
    }
}
