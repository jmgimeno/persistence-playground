plugins {
    application
}

repositories {
    mavenCentral()
}

application {
    // docker compose up -d --wait mongodb
    // ./gradlew :bookshop-mongodbun
    mainClass = "cat.udl.eps.amp.bookshop.mongodb.Main"
}

dependencies {
    implementation("org.mongodb:mongodb-driver-sync:5.17.0")
    runtimeOnly("org.slf4j:slf4j-simple:2.0.17")

    testImplementation(platform("org.junit:junit-bom:6.0.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    testImplementation(platform("org.testcontainers:testcontainers-bom:2.0.3"))
    testImplementation("org.testcontainers:testcontainers-junit-jupiter")
    testImplementation("org.testcontainers:testcontainers-mongodb")
}

tasks.test {
    useJUnitPlatform()
}
