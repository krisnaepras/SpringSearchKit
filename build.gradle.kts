plugins {
    java
    id("org.springframework.boot") version "4.1.0" apply false
    `maven-publish`
}

group = "io.github.springsearchkit"
version = "0.1.0"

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
        apply(plugin = "maven-publish")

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

        publishing {
            publications {
                create<MavenPublication>("mavenJava") {
                    from(components["java"])
                    pom {
                        name.set("SpringSearchKit - ${project.name}")
                        description.set("Open-source search infrastructure toolkit for Spring Boot applications")
                        url.set("https://github.com/krisnaepras/SpringSearchKit")
                        licenses {
                            license {
                                name.set("Apache License 2.0")
                                url.set("https://www.apache.org/licenses/LICENSE-2.0")
                            }
                        }
                        developers {
                            developer {
                                id.set("krisnaepras")
                                name.set("Krisna")
                            }
                        }
                        scm {
                            connection.set("scm:git:git://github.com/krisnaepras/SpringSearchKit.git")
                            developerConnection.set("scm:git:ssh://github.com/krisnaepras/SpringSearchKit.git")
                            url.set("https://github.com/krisnaepras/SpringSearchKit")
                        }
                    }
                }
            }
            repositories {
                maven {
                    name = "GitHubPackages"
                    url = uri("https://maven.pkg.github.com/krisnaepras/SpringSearchKit")
                    credentials {
                        username = project.findProperty("gpr.user") as String? ?: System.getenv("GITHUB_ACTOR")
                        password = project.findProperty("gpr.key") as String? ?: System.getenv("GITHUB_TOKEN")
                    }
                }
            }
        }
    }
}
