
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
    // Uses the module in this repository, and its version. The published artifact is "solutions.sulfura:hyperkit-boot-starter"
    implementation("solutions.sulfura:boot-starter")
    implementation("org.hsqldb:hsqldb:2.7.1")
    implementation("org.jspecify:jspecify:1.0.0")
    implementation("io.github.perplexhub:rsql-jpa-spring-boot-starter:7.0.0")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-api:3.2.1")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-webmvc-test")
}

tasks.test {
    useJUnitPlatform()
}