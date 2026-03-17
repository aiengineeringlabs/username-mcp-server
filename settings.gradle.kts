pluginManagement {
    repositories {
        maven {
            url = uri("http://artifactory.test.aus.netspend.net/artifactory/repo/")
            isAllowInsecureProtocol = true
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

rootProject.name = "username-mcp-server"
