dependencies {
    implementation(project(":spring-search-kit-core"))
    implementation(project(":spring-search-kit-elasticsearch"))
    implementation("co.elastic.clients:elasticsearch-java")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-validation")

    annotationProcessor(platform("org.springframework.boot:spring-boot-dependencies:4.1.0"))
    annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")
    annotationProcessor("org.springframework.boot:spring-boot-autoconfigure-processor")
}
