-- compose.yaml runs this file when it creates the database.
-- One schema for each example in which JPA creates the tables, so that they do not get mixed.
-- The tables of the repository example are in the default schema, "public".
CREATE SCHEMA associations;
CREATE SCHEMA single_table;
CREATE SCHEMA joined;
CREATE SCHEMA table_per_class;
CREATE SCHEMA concurrency;
