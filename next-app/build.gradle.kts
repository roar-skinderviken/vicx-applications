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
    workingDir.set(file("."))
    args.set(listOf("ci"))
}

tasks.register<NpmTask>("eslint") {
    dependsOn("installDependencies")
    workingDir.set(file("."))
    args.set(listOf("run", "eslint"))
}

tasks.register<NpmTask>("check") {
    dependsOn("eslint")
    workingDir.set(file("."))
    args.set(listOf("run", "test"))
}
