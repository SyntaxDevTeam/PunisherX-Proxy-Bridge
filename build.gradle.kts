import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import java.util.zip.ZipFile

plugins {
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.shadow) apply false
    alias(libs.plugins.dokka.javadoc) apply false
}

group = "pl.syntaxdevteam.punisher"
version = "1.2.1-R0.1-SNAPSHOT"
description = "Proxy bridges (Velocity, BungeeCord) that enforce PunisherX network bans from the shared database."

subprojects {
    group = rootProject.group
    version = rootProject.version

    // SQLite JDBC loads its native library from the test runtime classpath.
    tasks.withType<Test>().configureEach {
        jvmArgs("--enable-native-access=ALL-UNNAMED")
    }
}

tasks.register("buildAll") {
    group = "build"
    description = "Builds both proxy bridge modules"
    dependsOn(subprojects.map { "${it.path}:build" })
}

// Velocity downloads its database runtime through Libby. BungeeCord bundles it.
subprojects {
    val verifyDatabaseBundle = tasks.register("verifyDatabaseBundle") {
        group = "verification"
        description = "Checks the database runtime packaging contract for proxy JARs"
        doLast {
            val bundle = tasks.named<ShadowJar>("shadowJar")
            ZipFile(bundle.get().archiveFile.get().asFile).use { jar ->
                if (project.name == "punisherx-velocity-bridge") {
                    check(bundle.get().archiveFile.get().asFile.length() < 10_000_000) {
                        "Velocity bridge must stay below the 10 MB Hangar upload limit"
                    }
                    val forbidden = listOf("pl/syntaxdevteam/syntaxdb/", "com/zaxxer/hikari/",
                        "com/mysql/", "com/google/protobuf/", "org/sqlite/", "org/postgresql/", "com/microsoft/sqlserver/")
                    check(jar.entries().asSequence().none { entry -> forbidden.any { entry.name.startsWith(it) } }) {
                        "Database libraries must not be bundled in the Velocity bridge"
                    }
                    val manifest = requireNotNull(jar.getEntry("velocity-libraries.txt"))
                    val coordinates = jar.getInputStream(manifest).bufferedReader().use { it.readLines().filter(String::isNotBlank) }
                    check(coordinates == listOf(libs.syntaxdb.core, libs.hikari, libs.mysql.jdbc, libs.protobuf).map { it.get().toString() }) {
                        "Velocity runtime library manifest does not match the version catalog"
                    }
                    check(jar.getEntry("pl/syntaxdevteam/punisher/bridge/velocity/libs/libby/VelocityLibraryManager.class") != null) {
                        "Missing relocated Libby loader in the Velocity bridge"
                    }
                } else {
                    listOf(
                        "pl/syntaxdevteam/syntaxdb/Database.class",
                        "com/zaxxer/hikari/HikariDataSource.class",
                        "com/mysql/cj/jdbc/Driver.class",
                        "org/postgresql/Driver.class",
                        "org/sqlite/JDBC.class",
                        "com/microsoft/sqlserver/jdbc/SQLServerDriver.class",
                        "META-INF/services/java.sql.Driver",
                    ).forEach { entry ->
                        check(jar.getEntry(entry) != null) { "Database runtime is incomplete: missing $entry in ${project.name}" }
                    }
                }
            }
        }
    }
    pluginManager.withPlugin("com.gradleup.shadow") {
        verifyDatabaseBundle.configure { dependsOn(tasks.named("shadowJar")) }
        tasks.named("check") { dependsOn(verifyDatabaseBundle) }
    }
}
