plugins {
    java
    id("org.springframework.boot") version "4.1.0" apply false
}

group = "io.github.springsearchkit"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

subprojects {
    if (name != "spring-search-kit-bom") {
        apply(plugin = "java")

        group = rootProject.group
        version = rootProject.version

        java {
            toolchain {
                languageVersion = JavaLanguageVersion.of(25)
            }
        }

        repositories {
            mavenCentral()
        }

        dependencies {
            implementation(platform("org.springframework.boot:spring-boot-dependencies:4.1.0"))
        }

        tasks.withType<Test> {
            useJUnitPlatform()
        }
    }
}
