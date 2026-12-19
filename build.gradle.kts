import publishPlugins

plugins {
    id("org.jreleaser") version "1.22.0" apply false
    id("io.spring.dependency-management") version "1.1.7" apply false
    kotlin("jvm") version "2.4.21" apply false
    id("com.gradle.plugin-publish") version "2.0.0" apply false
}

repositories {
    mavenCentral()
}

allprojects {
    group = "solutions.sulfura"
    version = "7.1.0-SNAPSHOT"
}

subprojects {
    plugins.withType<JavaPlugin> {
        extensions.configure<JavaPluginExtension> {
            withSourcesJar()
        }
    }

    plugins.withType<MavenPublishPlugin> {
        extensions.configure<PublishingExtension> {
            publications {
                withType<MavenPublication> {
                    // Sources JAR will be automatically included because of withSourcesJar()
                }
            }
        }
    }
}

fun findTasksInSubprojectsByName(name: String): List<TaskProvider<*>> {
    return subprojects.filter {
        it.tasks.findByName(name) != null
    }.map {
        it.tasks.named(name)
    }
}

fun createTaskReferencesInIncludedBuildsByName(name: String): List<TaskReference> {
    // The root build includes itself (see settings.gradle.kts), skip it to avoid circular task dependencies
    return gradle.includedBuilds.filter { it.projectDir != rootDir }.map {
        it.task(name)
    }
}

val runSubprojectPublishTasks = tasks.register("runSubprojectPublishTasks") {
    group = "publishing"
    dependsOn()
    dependsOn(findTasksInSubprojectsByName("publish"))
}

val jreleaserFullRelease = tasks.register("jreleaserFullRelease") {
    group = "publishing"
    mustRunAfter(runSubprojectPublishTasks)
    dependsOn(findTasksInSubprojectsByName("jreleaserFullRelease"))
}

val publishPlugins = tasks.register("publishPlugins") {
    group = "publishing"

    mustRunAfter(runSubprojectPublishTasks)

    val isSnapshotVersion = version.toString().endsWith("-SNAPSHOT")

    if (isSnapshotVersion) {
        logger.info("Snapshot version $version, skipping plugin publishing")
        return@register
    }

    dependsOn(findTasksInSubprojectsByName("publishPlugins"))
    dependsOn(":hyperkit-dto-generator/maven-plugin:deploy")

}

tasks.findByPath(":hyperkit-dto-generator/maven-plugin:deploy")?.mustRunAfter(jreleaserFullRelease)

val publish = tasks.register("publish") {
    group = "publishing"
    dependsOn(
        runSubprojectPublishTasks,
        jreleaserFullRelease,
        publishPlugins,
        ":hyperkit-dto-generator:maven-plugin:deploy"
    )
}

val publishMavenPublicationToMavenLocal = tasks.register("publishMavenPublicationToMavenLocal") {
    group = "publishing"
    dependsOn(findTasksInSubprojectsByName("publishMavenPublicationToMavenLocal"))
}

// Tasks to run "dto-generation-maven-example" tasks

val cleanDtoGenerationMavenExample = tasks.register<MavenExec>("cleanDtoGenerationMavenExample") {
    group = "build"
    dependsOn(":hyperkit-dto-generator:maven-plugin:generatePomFromTemplate")
    workingDir = project.file("hyperkit-examples/dto-generation-maven-example")
    mavenGoal = "clean"
    args("-Dhyperkit.version=$version")
}

val compileDtoGenerationMavenExample = tasks.register<MavenExec>("compileDtoGenerationMavenExample") {
    group = "build"
    workingDir = project.file("hyperkit-examples/dto-generation-maven-example")
    mavenGoal = "compile"
    args("-Dhyperkit.version=$version")
    dependsOn(":hyperkit-dto-generator:maven-plugin:install")
}

val testDtoGenerationMavenExample = tasks.register<MavenExec>("testDtoGenerationMavenExample") {
    group = "verification"
    workingDir = project.file("hyperkit-examples/dto-generation-maven-example")
    mavenGoal = "test"
    args("-Dhyperkit.version=$version")
    dependsOn(compileDtoGenerationMavenExample)
}

val clean = tasks.register<DefaultTask>("clean") {
    group = "build"
    dependsOn(createTaskReferencesInIncludedBuildsByName(":clean"))
    dependsOn(findTasksInSubprojectsByName("clean"))
    dependsOn(cleanDtoGenerationMavenExample)
}

val test = tasks.register<Test>("test") {
    group = "verification"
    dependsOn(createTaskReferencesInIncludedBuildsByName(":test"))
    dependsOn(findTasksInSubprojectsByName("test"))
    dependsOn(testDtoGenerationMavenExample)
}

val check = tasks.register<Test>("check") {
    group = "verification"
    dependsOn(createTaskReferencesInIncludedBuildsByName(":check"))
    dependsOn(findTasksInSubprojectsByName("check"))
    dependsOn(testDtoGenerationMavenExample)
}