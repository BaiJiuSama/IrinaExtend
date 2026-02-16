plugins {
    kotlin("jvm") version "2.3.0"
    id("com.gradleup.shadow") version "8.3.0"
    id("xyz.jpenilla.run-paper") version "2.3.1"
}

group = "cn.irina"
version = "0.0.1"

repositories {
    maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/") {
        name = "spigotmc-repo"
    }
    
    mavenLocal()
    mavenCentral()
}

dependencies {
    compileOnly(fileTree("libs"))
    implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk8")
    
    implementation("org.mongodb:mongodb-driver-kotlin-coroutine:5.7.0-alpha0")
    implementation("io.github.revxrsal:lamp.common:4.0.0-rc.13")
    implementation("io.github.revxrsal:lamp.bukkit:4.0.0-rc.13")
    implementation("io.github.revxrsal:lamp.brigadier:4.0.0-rc.13")
}

val targetJavaVersion = 17
kotlin {
    jvmToolchain(targetJavaVersion)
}

tasks {
    processResources {
        filesMatching("**/plugin.yml") {
            expand(
                "version" to project.version,
                "buildTime" to System.currentTimeMillis()
            )
        }
    }
    
    compileJava {
        options.compilerArgs.add("-parameters")
    }
    
    withType<JavaCompile> {
        options.encoding = "UTF-8"
        options.compilerArgs.add("-nowarn")
    }
    
    shadowJar {
        mergeServiceFiles()
        
        archiveVersion.set(version.toString())
        archiveFileName.set("IrinaExtend-${version}.jar")
    }
    
    jar {
        enabled = false
    }
    
    build {
        dependsOn("shadowJar")
    }
}
