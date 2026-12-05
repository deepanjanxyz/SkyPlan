plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.kotlin.serialization)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.secrets)
}

android {
  namespace = "com.deepanjanxyz.skyplan"
  compileSdk { version = release(37) }

  defaultConfig {
    applicationId = "com.deepanjanxyz.skyplan"
    minSdk = 24
    targetSdk = 36
    versionCode = 1
    versionName = "1.0.0-alpha1"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  // do not remove: needed by the build pipeline
  //
  // Release signing comes from the environment so the release workflow can supply
  // it. The keystore is PKCS12; the JDK detects the store type from the file, so
  // no explicit store type is needed here.
  // A relative KEYSTORE_PATH is relative to the repository root, not to app/, so it
  // is resolved through rootProject. Plain file() inside this module would turn
  // "app/keystore.p12" into "app/app/keystore.p12" and the signing config would be
  // skipped, producing an unsigned release APK.
  val releaseKeystore =
    System.getenv("KEYSTORE_PATH")?.let { rootProject.file(it) } ?: rootProject.file("my-upload-key.p12")
  val releaseStorePass = System.getenv("SIGNING_STORE_PASSWORD") ?: System.getenv("STORE_PASSWORD")
  val releaseKeyAlias = System.getenv("SIGNING_KEY_ALIAS") ?: "upload"
  val releaseKeyPass = System.getenv("SIGNING_KEY_PASSWORD") ?: System.getenv("KEY_PASSWORD")
  val hasReleaseSigning =
    releaseKeystore.isFile && releaseStorePass != null && releaseKeyPass != null

  signingConfigs {
    if (hasReleaseSigning) {
      create("release") {
        storeFile = releaseKeystore
        storePassword = releaseStorePass
        keyAlias = releaseKeyAlias
        keyPassword = releaseKeyPass
      }
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      // do not remove: needed by the build pipeline
      if (hasReleaseSigning) {
        signingConfig = signingConfigs.getByName("release")
      }
    }
    debug {
      // do not remove: needed by the build pipeline
      signingConfig = signingConfigs.getByName("debugConfig")
    }
  }
  // Release signing is optional. Without it the release APK is simply unsigned,
  // so a local `assembleRelease` still succeeds while the release workflow fails
  // loudly at its apksigner step instead of publishing an unsigned APK.
  gradle.taskGraph.whenReady {
    if (!hasReleaseSigning && allTasks.any { it.name.endsWith("Release") }) {
      val missing =
        buildList {
          if (!releaseKeystore.isFile) add("a keystore file at ${releaseKeystore.path}")
          if (releaseStorePass == null) add("SIGNING_STORE_PASSWORD")
          if (releaseKeyPass == null) add("SIGNING_KEY_PASSWORD")
        }
      println(
        "\n\u26a0\ufe0f  WARNING: Release signing is not configured \u2014 missing ${missing.joinToString()}.\n" +
          "\u26a0\ufe0f  Building an UNSIGNED release APK instead.\n"
      )
    }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

// reads .env and .env.example
secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
}

// unused deps kept commented out
dependencies {
  implementation(project(":core:calendar"))
  implementation(project(":core:designsystem"))
  implementation(project(":core:localization"))
  implementation(project(":core:location"))
  implementation(project(":core:reminders"))
  implementation(project(":core:weather"))
  implementation(project(":features:today"))
  implementation(project(":features:calendar"))
  implementation(project(":features:reminders"))
  implementation(project(":features:weather"))
  implementation(project(":features:widgets"))

  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.navigation.compose)
  implementation(libs.androidx.work.runtime.ktx)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.kotlinx.serialization.json)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
}
