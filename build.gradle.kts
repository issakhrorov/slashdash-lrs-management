import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

buildscript {
  repositories {
    mavenCentral()
  }

  dependencies {
    classpath("org.flywaydb:flyway-database-postgresql:11.14.1")
    classpath("org.postgresql:postgresql:42.7.9")
  }
}

plugins {
  id("org.springframework.boot") version "4.0.2"
  id("io.spring.dependency-management") version "1.1.7"
  id("org.flywaydb.flyway") version "11.14.1"
  jacoco

  kotlin("jvm") version "2.3.10"
  kotlin("plugin.spring") version "2.3.10"
  kotlin("plugin.jpa") version "2.3.10"
}

group = "dev.slashdash"
version = "0.0.1-SNAPSHOT"

java {
  toolchain {
    languageVersion = JavaLanguageVersion.of(21)
  }
}

kotlin {
  compilerOptions {
    jvmTarget = JvmTarget.JVM_21
    freeCompilerArgs.addAll("-Xjsr305=strict")
  }
}

flyway {
  url = System.getenv("FLYWAY_URL") ?: "jdbc:postgresql://localhost:5432/course_import_test"
  user = System.getenv("FLYWAY_USER") ?: "issakhrorov"
  password = System.getenv("FLYWAY_PASSWORD") ?: "1111"
  configurations = arrayOf("runtimeClasspath")
  baselineOnMigrate = true
  baselineVersion = "0"
}

repositories {
  mavenCentral()
}

extra["springCloudVersion"] = "2025.1.0"

dependencies {
  implementation("org.springframework.boot:spring-boot-starter-web")
  implementation("org.springframework.boot:spring-boot-starter-validation")
  implementation("org.springframework.boot:spring-boot-starter-data-jpa")
  implementation("org.springframework.boot:spring-boot-starter-flyway")
  implementation("org.springframework.boot:spring-boot-starter-amqp")
  implementation("org.springframework.boot:spring-boot-starter-actuator")
  implementation("org.springframework.security:spring-security-crypto")
  implementation("org.springframework.cloud:spring-cloud-starter-openfeign")
  implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
  implementation("org.jetbrains.kotlin:kotlin-reflect")
  implementation("com.auth0:java-jwt:4.5.0")
  implementation("org.flywaydb:flyway-core")
  implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
  implementation("io.micrometer:micrometer-tracing-bridge-otel")
  implementation("io.opentelemetry:opentelemetry-exporter-otlp")
  runtimeOnly("io.micrometer:micrometer-registry-prometheus")
  runtimeOnly("org.flywaydb:flyway-database-postgresql")
  runtimeOnly("org.postgresql:postgresql")

  testImplementation("org.springframework.boot:spring-boot-starter-test")
  testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
  testImplementation(platform("org.testcontainers:testcontainers-bom:1.21.4"))
  testImplementation("org.testcontainers:junit-jupiter")
  testImplementation("org.testcontainers:postgresql")
  testImplementation("org.testcontainers:rabbitmq")
}

dependencyManagement {
  imports {
    mavenBom("org.springframework.cloud:spring-cloud-dependencies:${property("springCloudVersion")}")
  }
}

tasks.test {
  useJUnitPlatform()
  finalizedBy(tasks.jacocoTestReport)
}

val coverageExcludes = listOf(
  "**/*Application*",
  "**/config/**",
  "**/constant/**",
  "**/controller/**",
  "**/dto/**",
  "**/exception/**",
  "**/external/client/**",
  "**/external/dto/**",
  "**/external/feignConfig/**",
  "**/external/service/**",
  "**/messaging/**",
  "**/messaging/config/**",
  "**/model/**",
  "**/repo/**",
  "**/security/**",
  "**/service/course/**",
  "**/service/courseStructure/**",
  "**/service/enrollment/**",
  "**/service/parser/**",
  "**/util/**",
  "**/*\$*",
)

tasks.jacocoTestReport {
  dependsOn(tasks.test)
  reports {
    xml.required.set(true)
    html.required.set(true)
  }
  classDirectories.setFrom(
    files(classDirectories.files.map {
      fileTree(it) {
        exclude(coverageExcludes)
      }
    })
  )
}

tasks.jacocoTestCoverageVerification {
  dependsOn(tasks.jacocoTestReport)
  classDirectories.setFrom(tasks.jacocoTestReport.get().classDirectories)
  violationRules {
    rule {
      limit {
        minimum = "0.90".toBigDecimal()
      }
    }
  }
}

tasks.check {
  dependsOn(tasks.jacocoTestCoverageVerification)
}

val compileKotlin: KotlinCompile by tasks
compileKotlin.compilerOptions {
  freeCompilerArgs.set(listOf("-Xannotation-default-target=param-property"))
}
