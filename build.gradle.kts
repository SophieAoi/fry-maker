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
}

// Runnable fat-free jar: `./gradlew jar` -> build/libs/fry-maker-0.1.0.jar
tasks.jar {
    manifest {
        attributes["Main-Class"] = "com.frymaker.Main"
    }
}
