import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension
import org.jlleitschuh.gradle.ktlint.KtlintExtension

plugins {
    id("vicx-library")
    kotlin("jvm")
    id("org.jlleitschuh.gradle.ktlint")
}

configure<KotlinJvmProjectExtension> {
    jvmToolchain(24)
    compilerOptions {
        freeCompilerArgs.add("-Xjsr305=strict")
    }
}

configure<KtlintExtension> {
    val catalog = project.extensions.getByType<VersionCatalogsExtension>().named("libs")
    version = catalog.findVersion("ktlint-version").orElseThrow().requiredVersion
}
