plugins {
    application
}

repositories {
    mavenCentral()
}

application {
    // docker compose up -d --wait neo4j
    // ./gradlew :bookshop-neo4jun
    mainClass = "cat.udl.eps.amp.bookshop.neo4j.Main"
}

dependencies {
    implementation("org.neo4j.driver:neo4j-java-driver:6.5.0")
    runtimeOnly("org.slf4j:slf4j-simple:2.0.17")

    testImplementation(platform("org.junit:junit-bom:6.0.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    testImplementation(platform("org.testcontainers:testcontainers-bom:2.0.3"))
    testImplementation("org.testcontainers:testcontainers-junit-jupiter")
    testImplementation("org.testcontainers:testcontainers-neo4j")
}

tasks.test {
    useJUnitPlatform()
}
