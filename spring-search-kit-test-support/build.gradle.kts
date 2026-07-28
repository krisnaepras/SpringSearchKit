dependencies {
    implementation(project(":spring-search-kit-core"))
    implementation("org.springframework.boot:spring-boot-starter-data-elasticsearch-test")
    implementation("org.testcontainers:testcontainers-elasticsearch")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
