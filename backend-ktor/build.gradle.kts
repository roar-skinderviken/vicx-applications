import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    id("vicx-kotlin")
    alias(libs.plugins.ktor)
    alias(libs.plugins.kotlin.plugin.serialization)
}

application {
    mainClass = "io.ktor.server.netty.EngineMain"
}

dependencies {
    implementation(libs.ktor.server.di.jvm)
    implementation(libs.ktor.server.auth)
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.auth.jwt)

    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.cio)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.server.cors)
    implementation(libs.ktor.server.request.validation)

    implementation(libs.exposed.jdbc)
    implementation(libs.exposed.dao)
    implementation(libs.postgresql)
    implementation(libs.flyway.core)
    implementation(libs.flyway.postgres)
    implementation(libs.hikaricp)
    implementation(libs.exposed.core)
    implementation(libs.exposed.datetime)

    implementation(libs.graphql.kotlin.server)
    implementation(libs.graphql.kotlin.schema.generator)

    implementation(libs.ktor.server.netty)
    implementation(libs.logback.classic)
    implementation(libs.ktor.server.config.yaml)

    implementation(libs.spring.security.crypto)
    runtimeOnly(libs.commons.logging)
    implementation(libs.caffeine)
    implementation(libs.tika.core)
    implementation(libs.cohort.ktor)

    testImplementation(libs.bundles.kotlin.test)
    testImplementation(libs.ktor.server.test.host)
    implementation(libs.embedded.postgres)
    runtimeOnly(libs.embedded.postgres.binaries.darwin.arm64v8)
    runtimeOnly(libs.embedded.postgres.binaries.linux.arm64v8)
}

tasks.named<Jar>("jar") {
    enabled = false
}

tasks.named<ShadowJar>("shadowJar") {
    mergeServiceFiles()
}

tasks.named("processResources") {
    dependsOn("copyMigrations")
}

tasks.register<Copy>("copyMigrations") {
    description = "Copies database migration scripts from :database into the Ktor build resources."
    from(
        project(":database")
            .layout.projectDirectory
            .dir("src/main/resources/db/migration"),
    )
    into(layout.buildDirectory.dir("resources/main/db.migration"))
}
