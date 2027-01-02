
plugins {
    id("vicx-library")
    kotlin("jvm")
    id("org.jlleitschuh.gradle.ktlint")
}

val versionCatalog = extensions.getByType<VersionCatalogsExtension>().named("libs")

ktlint {
    version = versionCatalog.findVersion("ktlint.cli.version").get().requiredVersion
}
