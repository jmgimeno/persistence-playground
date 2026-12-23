plugins {
    java
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.mongodb:mongodb-driver-sync:5.17.0")
    implementation("org.neo4j.driver:neo4j-java-driver:6.5.0")
    runtimeOnly("org.slf4j:slf4j-simple:2.0.17")

    testImplementation(platform("org.junit:junit-bom:6.0.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    testImplementation(platform("org.testcontainers:testcontainers-bom:2.0.3"))
    testImplementation("org.testcontainers:testcontainers-junit-jupiter")
    testImplementation("org.testcontainers:testcontainers-mongodb")
    testImplementation("org.testcontainers:testcontainers-neo4j")
}

// ./gradlew :bookshop-nosql:mongodb  and  :bookshop-nosql:neo4j   (after "docker compose up", see the README)
for (database in listOf("mongodb", "neo4j")) {
    tasks.register<JavaExec>(database) {
        group = "application"
        description = "Runs the $database example"
        classpath = sourceSets.main.get().runtimeClasspath
        mainClass = "cat.udl.eps.amp.bookshop.nosql.$database.Main"
    }
}

tasks.test {
    useJUnitPlatform()
}
