pluginManagement {
    repositories {
        mavenLocal()
        gradlePluginPortal()
        mavenCentral()
    }
}

plugins {
    // Apply the foojay-resolver plugin to allow automatic download of JDKs
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "hyperkit"
include("hyperkit-dto-api")
include("hyperkit-dto-generator:core")
include("hyperkit-dto-generator:gradle-plugin")
include("hyperkit-dto-generator:maven-plugin")
include("hyperkit-entity-generator")
include("hyperkit-projections-dsl")
include("hyperkit-projection-spec-validator")
include("hyperkit-query-builder")
include("hyperkit-utils-standard-test-model")
include("hyperkit-utils:serialization:jackson2")
include("hyperkit-utils:serialization:jackson3")
include("hyperkit-utils:serialization:specification")
include("hyperkit-spring-support:boot-starter")
include("hyperkit-spring-support:boot-starter-web")
include("hyperkit-spring-support:boot-starter-jpa")
include("hyperkit-spring-support:boot-starter-openapi")
include("hyperkit-spring-support:boot-starter-jackson2")
include("hyperkit-spring-support:message-converter-jackson2")
include("hyperkit-spring-support:message-converter-jackson3")
include("hyperkit-spring-support:openapi")
include("hyperkit-spring-support:jpa")
include("hyperkit-spring-support:projection-field-alias-specification")
include("hyperkit-spring-support:web")
includeBuild("hyperkit-examples/dto-generation-gradle-example")
includeBuild("hyperkit-examples/entity-generation-example")
includeBuild("hyperkit-examples/spring-boot-controller-example")

// Make the modules in this build available to the examples
includeBuild(".")
