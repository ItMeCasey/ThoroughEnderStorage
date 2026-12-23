plugins {
    id("net.neoforged.moddev") version "2.0.150"
}

neoForge {
    version = property("mc_1_21_1_neoforge") as String

    runs {
        create("client") {
            client()
            programArguments.addAll("--width", "1280", "--height", "720")
        }
    }

    mods {
        create("thoroughenderstorage") {
            sourceSet(sourceSets.main.get())
        }
    }
}

sourceSets {
    main {
        java.srcDirs(
            rootProject.file("core/src/main/java"),
            rootProject.file("shared/common/src/main/java"),
            rootProject.file("shared/neoforge/src/main/java"),
            rootProject.file("shared/neoforge_1_21_1/src/main/java"),
            rootProject.file("shared/v1_21_1/src/main/java")
        )
        resources.srcDirs(
            rootProject.file("shared/common/src/main/resources"),
            rootProject.file("shared/neoforge/src/main/resources"),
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
    filesMatching("META-INF/neoforge.mods.toml") {
        expand("version" to project.version)
    }
}

dependencies {
}
