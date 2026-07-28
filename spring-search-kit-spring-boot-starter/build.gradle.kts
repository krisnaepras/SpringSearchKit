dependencies {
    implementation(project(":spring-search-kit-core"))
    implementation(project(":spring-search-kit-elasticsearch"))
    implementation("co.elastic.clients:elasticsearch-java")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-validation")
}
