import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt)
    id("com.google.devtools.ksp")
}

kotlin {
    jvmToolchain(17)
}

android {
    namespace = "com.javiervav.librarycatalog"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.javiervav.librarycatalog"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    // Release signing is read from keystore.properties in the project root (ADR-019).
    // Without that file the release is built unsigned.
    val keystorePropertiesFile = rootProject.file("keystore.properties")
    val keystoreProperties = Properties()
    if (keystorePropertiesFile.exists()) {
        keystorePropertiesFile.inputStream().use { keystoreProperties.load(it) }
    }

    // The first required key that is missing or blank in an existing file.
    val missingKeystoreKey =
        listOf("storeFile", "storePassword", "keyAlias", "keyPassword")
            .takeIf { keystorePropertiesFile.exists() }
            ?.firstOrNull { keystoreProperties.getProperty(it).isNullOrBlank() }

    // An incomplete file fails only the tasks that sign the release, so debug, tests and lint
    // still run. The message names the missing key; it never prints a value.
    if (missingKeystoreKey != null) {
        val message = "keystore.properties: missing key '$missingKeystoreKey' (see ADR-019)"
        val checkReleaseSigning = tasks.register("checkReleaseSigning") {
            doLast { throw GradleException(message) }
        }
        tasks.configureEach {
            if (name == "packageRelease" || name == "signReleaseBundle") {
                dependsOn(checkReleaseSigning)
            }
        }
    }

    signingConfigs {
        if (keystorePropertiesFile.exists() && missingKeystoreKey == null) {
            create("release") {
                storeFile = file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            optimization {
                enable = true
            }
            signingConfigs.findByName("release")?.let { signingConfig = it }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        // Required by jsoup on Android (ADR-005).
        isCoreLibraryDesugaringEnabled = true
    }
    buildFeatures {
        compose = true
    }
    lint {
        checkDependencies = true
        warningsAsErrors = true
        // Dependency updates are decided by ADR-016, not by Lint (ADR-020).
        disable += setOf("GradleDependency", "NewerVersionAvailable", "AndroidGradlePluginVersion")
    }
}

dependencies {
    implementation(project(":presentation"))
    implementation(project(":domain"))
    implementation(project(":data"))

    coreLibraryDesugaring(libs.desugar.jdk.libs.nio)

    implementation(libs.hilt.android)
    implementation(libs.coil)
    ksp(libs.hilt.compiler)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
