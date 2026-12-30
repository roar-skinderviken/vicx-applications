repositories {
    mavenCentral()
    maven("https://repo.spring.io/snapshot")
}

plugins {
    `java-library`
}

tasks.named<Test>("test") {
    useJUnitPlatform()
    jvmArgs(
        "-Xshare:off",
        "-XX:+EnableDynamicAgentLoading",
    )
}
