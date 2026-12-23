plugins {
    id("net.minecraftforge.gradle") version "7.0.42"
}

sourceSets {
    main {
        java.srcDirs(
            rootProject.file("core/src/main/java"),
            rootProject.file("shared/common/src/main/java"),
            rootProject.file("shared/forge/src/main/java"),
            rootProject.file("shared/forge_1_21_1/src/main/java"),
            rootProject.file("shared/v1_21_1/src/main/java")
        )
        resources.srcDirs(
            rootProject.file("shared/common/src/main/resources"),
            rootProject.file("shared/forge/src/main/resources"),
            rootProject.file("shared/v1_21_1/src/main/resources")
        )
    }
}

tasks.processResources {
    inputs.property("version", project.version)
    // 1.21.1 writes recipe ingredients as objects: its own copies in shared/v1_21_1 replace the common ones
    filesMatching("data/thoroughenderstorage/recipe/*.json") {
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
    }
    filesMatching("META-INF/mods.toml") {
        expand("version" to project.version)
    }
}

dependencies {
    implementation(minecraft.dependency("net.minecraftforge:forge:${property("mc_1_21_1_forge")}"))
}
