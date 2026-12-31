plugins {
    application
}

repositories {
    mavenCentral()
}

application {
    // docker compose up -d --wait postgresql
    // ./gradlew :bookshop-postgresql:run --args=jdbc     (or --args=jpa)
    mainClass = "cat.udl.eps.amp.bookshop.repository.Main"
    applicationDefaultJvmArgs = listOf("-Dorg.jboss.logging.provider=slf4j")   // a quieter Hibernate
}

dependencies {
    implementation("jakarta.persistence:jakarta.persistence-api:3.2.0")
    implementation("org.hibernate.orm:hibernate-core:7.2.7.Final")
    runtimeOnly("org.hibernate.orm:hibernate-hikaricp:7.2.7.Final")     // JPA with the HikariCP pool
    implementation("org.postgresql:postgresql:42.7.10")
    implementation("com.zaxxer:HikariCP:7.1.0")
    implementation("org.flywaydb:flyway-database-postgresql:13.15.0")
    runtimeOnly("org.slf4j:slf4j-simple:2.0.17")

    testImplementation(platform("org.junit:junit-bom:6.0.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    testImplementation(platform("org.testcontainers:testcontainers-bom:2.0.3"))
    testImplementation("org.testcontainers:testcontainers-junit-jupiter")
    testImplementation("org.testcontainers:testcontainers-postgresql")
}

// Other programs: ./gradlew :bookshop-postgresql:tables, and the same with "pool" and "migrate"
for ((name, program, about) in listOf(
    Triple("tables", "Tables", "Prints the tables of the associations and inheritance examples"),
    Triple("pool", "pool.Main", "Compares opening connections with reusing them"),
    Triple("migrate", "migrations.Main", "Applies the pending migrations with Flyway"),
)) {
    tasks.register<JavaExec>(name) {
        group = "application"
        description = about
        classpath = sourceSets.main.get().runtimeClasspath
        mainClass = "cat.udl.eps.amp.bookshop.$program"
        systemProperty("org.jboss.logging.provider", "slf4j")
    }
}

tasks.test {
    useJUnitPlatform()
    systemProperty("org.jboss.logging.provider", "slf4j")
}
