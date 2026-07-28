plugins {
    `java-platform`
    `maven-publish`
}

javaPlatform {
    allowDependencies()
}

dependencies {
    constraints {
        api(project(":spring-search-kit-core"))
        api(project(":spring-search-kit-elasticsearch"))
        api(project(":spring-search-kit-spring-boot-starter"))
        api(project(":spring-search-kit-rest-api"))
        api(project(":spring-search-kit-test-support"))
    }
}

publishing {
    publications {
        create<MavenPublication>("bom") {
            from(components["javaPlatform"])
        }
    }
}
