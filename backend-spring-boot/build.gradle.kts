plugins {
    id("vicx-spring-boot")
    id("vicx-kotlin")
    kotlin("plugin.spring")
    alias(libs.plugins.git.properties)
}

dependencies {
    implementation(libs.jackson.module.kotlin)
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-security-oauth2-resource-server")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-cache")
    implementation("org.springframework.boot:spring-boot-starter-graphql")
    implementation("org.springframework.boot:spring-boot-starter-restclient")
    implementation("org.springframework.boot:spring-boot-starter-webclient")

    implementation(libs.springdoc.openapi)

    implementation("com.github.ben-manes.caffeine:caffeine")
    implementation(libs.tika.core)

    // logging
    // runtimeOnly(libs.logback.access.spring.boot.starter) TODO
    runtimeOnly(libs.logstash.logback.encoder)

    // database
    implementation(project(":database"))
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    runtimeOnly("com.h2database:h2")
    runtimeOnly("org.flywaydb:flyway-database-postgresql")
    runtimeOnly("org.postgresql:postgresql")

    // test
    testImplementation(libs.bundles.spring.kotlin.test)
    testImplementation(libs.bundles.kotlin.test)
    testImplementation("org.springframework.boot:spring-boot-starter-test") {
        exclude(module = "mockito-core")
    }

    testImplementation("io.projectreactor:reactor-test")

    testImplementation("org.springframework.boot:spring-boot-webtestclient")
    testImplementation("org.springframework.boot:spring-boot-restclient-test")
    testImplementation("org.springframework.boot:spring-boot-webmvc-test")
    testImplementation("org.springframework.boot:spring-boot-graphql-test")
    testImplementation("org.springframework.boot:spring-boot-webflux-test")
}

springBoot {
    mainClass = "no.vicx.backend.VicxBackendApplicationKt"
}

tasks.named<Jar>("jar") {
    enabled = false
}
