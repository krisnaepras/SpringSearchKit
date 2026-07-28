plugins {
    id("org.springframework.boot")
}

dependencies {
    implementation(project(":spring-search-kit-core"))
    implementation(project(":spring-search-kit-elasticsearch"))
    implementation(project(":spring-search-kit-spring-boot-starter"))
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("co.elastic.clients:elasticsearch-java")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.8.6")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.boot:spring-boot-starter-actuator-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
