import org.jetbrains.intellij.platform.gradle.TestFrameworkType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.5.0"
    id("org.jetbrains.intellij.platform") version "2.20.1"
    id("org.jetbrains.intellij.platform.grammarkit") version "2.20.1"
}

group = "com.grit.ideaplugins"
version = "2.1.0"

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
        testFramework(TestFrameworkType.Bundled)
        testFramework(TestFrameworkType.Platform)
        bundledPlugin("com.intellij.java")
        bundledPlugin("org.jetbrains.kotlin")
        bundledPlugin("org.intellij.plugins.markdown")
    }
}

intellijPlatform {
    pluginConfiguration {
        ideaVersion {
            sinceBuild = "233"
        }

        changeNotes = """
      Supports cross-module links, and links to methods as well. 
      Added Folding Support for links in markdown files. 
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
        pathToParser.set("/com/grit/ideaplugins/cds/lang/parser/JDocParser.java")
        pathToPsiRoot.set("/com/grit/ideaplugins/cds/lang/psi")
        purgeOldFiles.set(true)
    }

    generateLexer {
        sourceFile.set(file("src/main/grammars/JDoc.flex"))
        targetOutputDir.set(file("build/main/gen/com/grit/ideaplugins/cds/lang/lexer"))
        purgeOldFiles.set(true)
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
