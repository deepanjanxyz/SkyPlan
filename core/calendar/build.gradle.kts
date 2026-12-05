plugins {
  alias(libs.plugins.android.library)
}

android {
  namespace = "com.deepanjanxyz.skyplan.core.calendar"
  compileSdk = 37

  defaultConfig {
    minSdk = 24
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
}

dependencies {
  implementation(project(":core:localization"))
  implementation(libs.androidx.core.ktx)
  testImplementation(libs.junit)
}
