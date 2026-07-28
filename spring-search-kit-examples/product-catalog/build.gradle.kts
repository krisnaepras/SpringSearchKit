plugins {
    id("org.springframework.boot")
}

dependencies {
    implementation(project(":spring-search-kit-spring-boot-starter"))
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
}
