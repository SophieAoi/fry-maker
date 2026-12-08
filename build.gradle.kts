plugins {
    application
}

group = "com.frymaker"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// Compile for Java 21 bytecode (with whatever JDK 21+ is installed) so the game runs on any JDK 21+.
tasks.withType<JavaCompile>().configureEach {
    options.release = 21
    options.encoding = "UTF-8"
}

application {
    mainClass = "com.frymaker.Main"
}

tasks.test {
    useJUnitPlatform()
    // Tests draw into images but never open windows.
    systemProperty("java.awt.headless", "true")
}

// `./gradlew sounds` re-synthesizes the .wav files in src/main/resources/sounds.
tasks.register<Exec>("sounds") {
    group = "art"
    description = "Synthesizes the sound effects and music loop into .wav files."
    val java = "${System.getProperty("java.home")}/bin/java"
    commandLine(java, "art/tools/BuildSounds.java", "src/main/resources/sounds")
}

// `./gradlew sprites` rebuilds the PNGs in src/main/resources/sprites from art/sprites/*.txt.
tasks.register<Exec>("sprites") {
    group = "art"
    description = "Converts the text sprites in art/sprites into PNG sprite sheets."
    val java = "${System.getProperty("java.home")}/bin/java"
    commandLine(java, "art/tools/BuildSprites.java", "art/sprites", "src/main/resources/sprites")
}

// `./gradlew appIcon` rebuilds packaging/icon.png (and FryMaker.icns on macOS) from the sprites.
tasks.register<Exec>("appIcon") {
    group = "art"
    description = "Builds the app icon from the box-of-fries sprite."
    val java = "${System.getProperty("java.home")}/bin/java"
    commandLine(java, "art/tools/BuildIcon.java", "src/main/resources/sprites", "packaging")
}

// Runnable jar: `./gradlew jar` -> build/libs/fry-maker-1.0.0.jar (no dependencies to bundle).
tasks.jar {
    manifest {
        attributes["Main-Class"] = "com.frymaker.Main"
        attributes["Implementation-Version"] = project.version
    }
}

// ---------------------------------------------------------------- release packaging
//
// `./gradlew packageApp` -> build/dist/Fry Maker.app   (a double-clickable app, Java included)
// `./gradlew packageDmg` -> build/dist/Fry Maker-1.0.0.dmg   (a disk image to share)
//
// Uses jpackage from the JDK running Gradle. Each OS builds its own kind of app
// (.app/.dmg on macOS, .exe/.msi on Windows, .deb/.rpm on Linux).

val appName = "Fry Maker"
val isMac = System.getProperty("os.name").lowercase().contains("mac")
val jdkBin = "${System.getProperty("java.home")}/bin"
val distDir = layout.buildDirectory.dir("dist")
// jpackage signs the app, and macOS refuses to sign inside iCloud-synced folders (like the Desktop),
// because iCloud tags new folders with extra file attributes. So build in the temp folder, then copy.
val packagingDir = File(System.getProperty("java.io.tmpdir"), "fry-maker-dist")

// jpackage bundles everything in its input folder, so give it just the game jar.
val stageJar by tasks.registering(Sync::class) {
    from(tasks.jar)
    into(layout.buildDirectory.dir("jpackage-input"))
}

fun jpackageArgs(type: String): List<String> {
    val args = mutableListOf(
        "$jdkBin/jpackage",
        "--type", type,
        "--name", appName,
        "--app-version", project.version.toString(),
        "--vendor", appName,
        "--description", "A pixel-art game about making and serving fries",
        "--input", layout.buildDirectory.dir("jpackage-input").get().asFile.path,
        "--main-jar", "fry-maker-${project.version}.jar",
        "--main-class", "com.frymaker.Main",
        "--dest", packagingDir.path,
        // Only bundle the parts of Java the game uses, to keep the app small.
        "--add-modules", "java.desktop",
        "--jlink-options", "--strip-debug --no-header-files --no-man-pages",
    )
    if (isMac) {
        args += listOf("--icon", "packaging/FryMaker.icns", "--mac-package-identifier", "com.frymaker.game")
    } else if (System.getProperty("os.name").lowercase().contains("linux")) {
        args += listOf("--icon", "packaging/icon.png")
    }
    return args
}

/** Copies a finished package from the temp folder into build/dist. `ditto` keeps app bundles intact. */
fun copyToDist(name: String) {
    val from = File(packagingDir, name)
    val to = distDir.get().asFile.resolve(name)
    to.deleteRecursively()
    to.parentFile.mkdirs()
    val cmd = if (isMac) listOf("ditto", from.path, to.path) else listOf("cp", "-R", from.path, to.path)
    check(ProcessBuilder(cmd).inheritIO().start().waitFor() == 0) { "Copying $name failed" }
    println("Built ${to.path}")
}

tasks.register<Exec>("packageApp") {
    group = "distribution"
    description = "Builds a double-clickable app with Java bundled, in build/dist."
    dependsOn(stageJar)
    val name = if (isMac) "$appName.app" else appName
    doFirst { File(packagingDir, name).deleteRecursively() }
    commandLine(jpackageArgs("app-image"))
    doLast { copyToDist(name) }
}

tasks.register<Exec>("packageDmg") {
    group = "distribution"
    description = "Builds a .dmg disk image of the app in build/dist (macOS only)."
    dependsOn(stageJar)
    onlyIf { isMac }
    val name = "$appName-${project.version}.dmg"
    doFirst { File(packagingDir, name).delete() }
    commandLine(jpackageArgs("dmg"))
    doLast { copyToDist(name) }
}
