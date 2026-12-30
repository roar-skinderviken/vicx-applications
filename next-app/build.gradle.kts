import com.github.gradle.node.npm.task.NpmTask

plugins {
    id("com.github.node-gradle.node") version "7.1.0"
}

node {
    version.set("26.15.1")
    npmVersion.set("12.2.3")
    download.set(true)
}

tasks.register<NpmTask>("installDependencies") {
    description = "Installs npm dependencies from the lockfile using npm ci."
    workingDir.set(file("."))
    args.set(listOf("ci"))
}

tasks.register<NpmTask>("eslint") {
    description = "Lints the Next.js application with ESLint."
    dependsOn("installDependencies")
    workingDir.set(file("."))
    args.set(listOf("run", "eslint"))
}

tasks.register<NpmTask>("check") {
    description = "Runs ESLint and the Next.js test suite."
    dependsOn("eslint")
    workingDir.set(file("."))
    args.set(listOf("run", "test"))
}
