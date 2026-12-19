package solutions.sulfura.hyperkit.generators.entity

import org.gradle.testfixtures.ProjectBuilder
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import solutions.sulfura.hyperkit.generators.entity.plugin.GenerateEntitiesTask
import solutions.sulfura.hyperkit.generators.entity.plugin.HyperKitEntityGeneratorExtension
import solutions.sulfura.hyperkit.generators.entity.plugin.HyperKitEntityGeneratorPlugin

/**
 * Verifies that the project properties override the matching values of the plugin extension
 */
class HyperKitEntityGeneratorPluginPropertiesTest {

    private fun createTask(projectProperties: Map<String, String>): GenerateEntitiesTask {

        val project = ProjectBuilder.builder().build()
        projectProperties.forEach { (name, value) -> project.extensions.extraProperties.set(name, value) }
        project.pluginManager.apply(HyperKitEntityGeneratorPlugin::class.java)

        val extension = project.extensions.getByType(HyperKitEntityGeneratorExtension::class.java)
        extension.databaseUrl.set("jdbc:hsqldb:mem:test")
        extension.databaseDriver.set("org.hsqldb.jdbcDriver")
        extension.basePackage.set("extension.entities")

        return project.tasks.named("generateEntities", GenerateEntitiesTask::class.java).get()
    }

    @Test
    @DisplayName("The tableNamePattern property should not change the base package")
    fun tableNamePatternPropertyShouldNotChangeBasePackage() {

        val task = createTask(mapOf("hyperkit.entityGenerator.tableNamePattern" to "APP_%"))

        assertEquals("APP_%", task.tableNamePattern.get())
        assertEquals("extension.entities", task.basePackage.get())
    }

    @Test
    @DisplayName("The basePackage property should override the base package")
    fun basePackagePropertyShouldOverrideBasePackage() {

        val task = createTask(mapOf("hyperkit.entityGenerator.basePackage" to "property.entities"))

        assertEquals("property.entities", task.basePackage.get())
    }

}
