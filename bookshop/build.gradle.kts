plugins {
    application
}

repositories {
    mavenCentral()
}

application {
    // ./gradlew :bookshop:run --args=jdbc     (or --args=jpa)
    mainClass = "cat.udl.eps.amp.bookshop.dao.Main"
    applicationDefaultJvmArgs = listOf("-Dorg.jboss.logging.provider=slf4j")   // a quieter Hibernate
}

dependencies {
    implementation("jakarta.persistence:jakarta.persistence-api:3.2.0")
    implementation("org.hibernate.orm:hibernate-core:7.2.7.Final")
    implementation("com.h2database:h2:2.4.240")
    implementation("org.postgresql:postgresql:42.7.10")
    runtimeOnly("org.slf4j:slf4j-simple:2.0.17")

    testImplementation(platform("org.junit:junit-bom:6.0.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    testImplementation(platform("org.testcontainers:testcontainers-bom:2.0.3"))
    testImplementation("org.testcontainers:testcontainers-junit-jupiter")
    testImplementation("org.testcontainers:testcontainers-postgresql")
}

// The tables that JPA creates for each example: ./gradlew :bookshop:tables
tasks.register<JavaExec>("tables") {
    group = "application"
    description = "Prints the tables of the associations and inheritance examples"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "cat.udl.eps.amp.bookshop.Tables"
    systemProperty("org.jboss.logging.provider", "slf4j")
}

tasks.test {
    useJUnitPlatform()
    systemProperty("org.jboss.logging.provider", "slf4j")
}
