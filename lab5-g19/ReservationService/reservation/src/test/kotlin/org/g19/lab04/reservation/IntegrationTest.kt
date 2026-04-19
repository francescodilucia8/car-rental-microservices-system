package org.g19.lab04.reservation

import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.util.TestPropertyValues
import org.springframework.context.ApplicationContextInitializer
import org.springframework.context.ConfigurableApplicationContext
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.context.TestPropertySource

import org.testcontainers.containers.PostgreSQLContainer

@SpringBootTest
@ContextConfiguration(initializers = [IntegrationTest.Initializer::class])
@TestPropertySource(properties = ["spring.flyway.enabled=false"])
abstract class IntegrationTest {
    companion object {
        // pick the image tag matching your prod/postgres version
        private val db = PostgreSQLContainer<Nothing>("postgres:15").apply {
            // looks for src/test/resources/schema.sql on the classpath
            withInitScript("sql/schema.sql")
        }
    }

    class Initializer : ApplicationContextInitializer<ConfigurableApplicationContext> {
        override fun initialize(ctx: ConfigurableApplicationContext) {
            db.start()
            TestPropertyValues.of(
                "spring.datasource.url=${db.jdbcUrl}",
                "spring.datasource.username=${db.username}",
                "spring.datasource.password=${db.password}",
                "spring.flyway.enabled=false"
            ).applyTo(ctx.environment)
        }
    }
}
