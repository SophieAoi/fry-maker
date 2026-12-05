plugins {
    application
}

group = "com.frymaker"
version = "0.1.0"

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

// Runnable fat-free jar: `./gradlew jar` -> build/libs/fry-maker-0.1.0.jar
tasks.jar {
    manifest {
        attributes["Main-Class"] = "com.frymaker.Main"
    }
}
