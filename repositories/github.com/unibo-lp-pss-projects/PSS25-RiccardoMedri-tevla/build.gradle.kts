
plugins {
    java
    application
    id("org.openjfx.javafxplugin") version "0.1.0"

    id("org.danilopianini.unibo-oop-gradle-plugin") version "2.0.22"
}

java { toolchain { languageVersion.set(JavaLanguageVersion.of(21)) } }


group = "it.unibo"
version = "0.1.0-SNAPSHOT"

val javaFxVersion = "26"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(26))
    }
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.12.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    /*
     * The OpenJFX Gradle plugin normally adds JavaFX native dependencies
     * for the current platform only.
     *
     * These explicit runtime dependencies force the fat JAR to contain
     * JavaFX native binaries for the main desktop platforms, so the same
     * tevla.jar can run on Linux, Windows and macOS.
     */
    val javaFxModules = listOf("base", "graphics", "controls", "fxml")
    val javaFxPlatforms = listOf(
        "linux",
        "linux-aarch64",
        "win",
        "mac",
        "mac-aarch64"
    )

    javaFxPlatforms.forEach { platform ->
        javaFxModules.forEach { module ->
            runtimeOnly("org.openjfx:javafx-$module:$javaFxVersion:$platform")
        }
    }
}

javafx {
    version = javaFxVersion

    /*
     * controls and fxml are the modules directly used by the application.
     * base and graphics are listed explicitly because fat-JAR packaging is
     * more robust when all JavaFX runtime modules are visible as top-level
     * modules.
     */
    modules = listOf(
        "javafx.base",
        "javafx.graphics",
        "javafx.controls",
        "javafx.fxml"
    )
}

application {
    mainClass.set("it.unibo.tevla.Launcher")

    /*
     * Used when running the application with:
     * ./gradlew run
     */
    applicationDefaultJvmArgs = listOf("--enable-native-access=javafx.graphics")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.test {
    useJUnitPlatform()
}

tasks.jar {
    manifest {
        attributes(
            "Main-Class" to application.mainClass.get(),
            "Enable-Native-Access" to "ALL-UNNAMED"
        )
    }
}

val fatJar by tasks.registering(Jar::class) {
    group = "distribution"
    description = "Builds the executable fat JAR with the application classes and runtime dependencies."

    archiveFileName.set("tevla.jar")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    manifest {
        attributes(
            "Main-Class" to application.mainClass.get(),
            "Enable-Native-Access" to "ALL-UNNAMED"
        )
    }

    from(sourceSets.main.get().output)

    dependsOn(configurations.runtimeClasspath)

    from({
        configurations.runtimeClasspath.get()
            .filter { dependency -> dependency.name.endsWith(".jar") }
            .map { dependency -> zipTree(dependency) }
    })

    exclude(
        "META-INF/*.SF",
        "META-INF/*.RSA",
        "META-INF/*.DSA",
        "module-info.class",
        "META-INF/versions/**/module-info.class"
    )
}

tasks.named("build") {
    dependsOn(fatJar)
}