plugins {
    java
    id("org.springframework.boot") version "3.5.11"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.example"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

repositories {
    maven {
        url = uri("http://artifactory.test.aus.netspend.net/artifactory/repo/")
        isAllowInsecureProtocol = true
    }
    mavenCentral()
}

extra["springAiVersion"] = "1.1.2"

dependencies {
    /*
     * SSE Transport: spring-ai-starter-mcp-server-webmvc runs an embedded
     * web server and exposes MCP tools over HTTP + Server-Sent Events.
     * Clients connect to http://localhost:8080/sse to discover & call tools.
     *
     * For Stdio transport (no HTTP, communicates via stdin/stdout), swap this
     * with: implementation("org.springframework.ai:spring-ai-starter-mcp-server")
     */
    implementation("org.springframework.ai:spring-ai-starter-mcp-server-webmvc")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.ai:spring-ai-bom:${property("springAiVersion")}")
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}

tasks.named<org.springframework.boot.gradle.tasks.run.BootRun>("bootRun") {
    doFirst {
        val process = ProcessBuilder("podman", "machine", "inspect", "--format", "{{.ConnectionInfo.PodmanSocket.Path}}")
            .redirectErrorStream(true)
            .start()
        val socketPath = process.inputStream.bufferedReader().readText().trim()
        process.waitFor()
        if (socketPath.isNotEmpty() && process.exitValue() == 0) {
            environment("DOCKER_HOST", "unix://$socketPath")
            logger.lifecycle("Using Podman socket: unix://$socketPath")
        }
    }
}
