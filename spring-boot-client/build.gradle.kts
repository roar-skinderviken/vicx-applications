plugins {
    id("vicx-spring-boot")
    id("vicx-kotlin")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(24)
    }
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-thymeleaf")
    implementation("org.springframework.boot:spring-boot-starter-security-oauth2-client")
    implementation("org.springframework.boot:spring-boot-restclient")
    implementation("org.springframework:spring-webflux")
    implementation("org.webjars:webjars-locator-core")
    implementation(libs.webjars.bootstrap)
}

springBoot {
    mainClass = "sample.DemoClientApplication"
}

tasks.named<Jar>("jar") {
    enabled = false
}
