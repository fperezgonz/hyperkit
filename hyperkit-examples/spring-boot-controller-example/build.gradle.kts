
plugins {
    java
    application
    id("org.springframework.boot") version "4.2.0"
    id("io.spring.dependency-management") version "1.1.7"
    id("solutions.sulfura.hyperkit-dto-generator") version "6.2.2-RELEASE"
    id("solutions.sulfura.hyperkit-entity-generator") version "6.2.2-RELEASE"
}

hyperKitEntityGenerator {
    databaseUrl="jdbc:hsqldb:hsqldb/timer;shutdown=true"
    databaseDriver="org.hsqldb.jdbcDriver"
}

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
        vendor = JvmVendorSpec.ADOPTIUM
    }
}

application {
    mainClass = "solutions.sulfura.hyperkit.examples.App"
}

// Configure the plugin in this block
//hyperKitDtoGenerator {
//    rootOutputPath = "src/main/java/"
//}

dependencies {
    implementation("solutions.sulfura:hyperkit-spring-boot-starter:6.2.2-RELEASE")
    implementation("org.hsqldb:hsqldb:2.7.1")
    implementation("org.jspecify:jspecify:1.0.0")
    implementation("io.github.perplexhub:rsql-jpa-spring-boot-starter:7.0.0")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-web")
    // Hyperkit 6.x reads and writes DTOs using Jackson 2, but Spring Boot 4 uses Jackson 3 by default
    implementation("org.springframework.boot:spring-boot-jackson2")
    // Hyperkit 6.x needs springdoc 2.x. Springdoc 3 uses Jackson 3, and requires Hyperkit 7+
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-api:2.8.16")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-webmvc-test")
}

tasks.test {
    useJUnitPlatform()
}