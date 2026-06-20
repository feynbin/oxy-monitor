// oxy-monitor server module — Spring Boot 4.1 + WebFlux + R2DBC + jOOQ
plugins {
    java
    id("org.springframework.boot")
    id("io.spring.dependency-management")
}

description = "oxy-monitor server"

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-data-r2dbc")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-webflux")
    developmentOnly("org.springframework.boot:spring-boot-devtools")

    // R2DBC PostgreSQL driver + connection pool
    runtimeOnly("org.postgresql:r2dbc-postgresql")
    runtimeOnly("io.r2dbc:r2dbc-pool")

    // PostgreSQL JDBC driver — for jOOQ codegen (build-time only, not runtime)
    runtimeOnly("org.postgresql:postgresql")

    // jOOQ — type-safe SQL DSL, supports R2DBC since 3.15+
    implementation("org.jooq:jooq")

    // JSON structured logging for file output
    implementation("net.logstash.logback:logstash-logback-encoder:7.4")

    testImplementation("org.springframework.boot:spring-boot-starter-actuator-test")
    testImplementation("org.springframework.boot:spring-boot-starter-data-r2dbc-test")
    testImplementation("org.springframework.boot:spring-boot-starter-validation-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webflux-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
