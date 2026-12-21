import org.jetbrains.intellij.platform.gradle.TestFrameworkType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.5.0"
    id("org.jetbrains.intellij.platform") version "2.20.1"
    id("org.jetbrains.intellij.platform.grammarkit") version "2.20.1"
}

group = "com.grit.ideaplugins"
version = "2.1.2"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

// Configure Gradle IntelliJ Plugin
// Read more: https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin.html
dependencies {
    testImplementation("junit:junit:4.13.2")
    intellijPlatform {
        intellijIdea("2026.2")
        testFrameworks(TestFrameworkType.Platform, TestFrameworkType.JUnit5)
        bundledPlugin("com.intellij.java")
        bundledPlugin("org.jetbrains.kotlin")
        bundledPlugin("org.intellij.plugins.markdown")
    }
}

intellijPlatform {
    pluginConfiguration {
        ideaVersion {
            sinceBuild = "261"
        }

        changeNotes = """
      New link format with inspection and quickfix to auto-convert from the legacy format.
      The new format offers full support for cross-referencing and refactoring of links.
      Highlight invalid links.
      Add support for local links (with only an artifactId).
    """.trimIndent()
    }
}

kotlin {
    jvmToolchain(25)
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_25)
    }
}

sourceSets {
    main {
        java.srcDirs("build/main/gen")
    }
}

tasks {
    generateParser {
        sourceFile.set(file("src/main/grammars/JDoc.bnf"))
        targetRootOutputDir.set(file("build/main/gen"))
        pathToParser.set("/com/grit/ideaplugins/jdoclink/lang/parser/JDocParser.java")
        pathToPsiRoot.set("/com/grit/ideaplugins/jdoclink/lang/psi")
        purgeOldFiles.set(true)
    }

    generateLexer {
        sourceFile.set(file("src/main/grammars/JDoc.flex"))
        targetRootOutputDir.set(file("build/main/gen"))
    }

    named("compileKotlin") {
        dependsOn(generateParser, generateLexer)
    }

    // Set the JVM compatibility versions
    withType<JavaCompile> {
        sourceCompatibility = "25"
        targetCompatibility = "25"
    }

    if(providers.environmentVariable("JETBRAINS_MARKETPLACE_CERTIFICATE_CHAIN").isPresent) {
        signPlugin {
            certificateChainFile = file(providers.environmentVariable("JETBRAINS_MARKETPLACE_CERTIFICATE_CHAIN"))
            privateKeyFile = file(providers.environmentVariable("JETBRAINS_MARKETPLACE_PRIVATE_KEY"))
            password.set(providers.environmentVariable("JETBRAINS_MARKETPLACE_PRIVATE_KEY_PASSWORD"))
        }

        publishPlugin {
            token.set(providers.environmentVariable("JETBRAINS_MARKETPLACE_PUBLISH_TOKEN"))
        }
    }
}
