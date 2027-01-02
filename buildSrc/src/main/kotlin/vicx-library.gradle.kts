repositories {
    mavenCentral()
    maven("https://repo.spring.io/snapshot")
}

plugins {
    `java-library`
}

val versionCatalog = extensions.getByType<VersionCatalogsExtension>().named("libs")
val javaVersion = versionCatalog.findVersion("java.version").get().requiredVersion.toInt()

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(javaVersion)
    }
}

tasks.named<Test>("test") {
    useJUnitPlatform()
    jvmArgs(
        "-Xshare:off",
        "-XX:+EnableDynamicAgentLoading",
    )
}
