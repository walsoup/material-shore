plugins {
  id("com.android.application")
  id("org.jetbrains.kotlin.plugin.compose")
  id("io.github.takahirom.roborazzi")
}

android {
  namespace = "com.material.shore.sample"
  compileSdk { version = release(37) { minorApiLevel = 2 } }
  defaultConfig {
    applicationId = "com.material.shore.sample"
    minSdk = 26
    targetSdk = 37
    versionCode = 1
    versionName = "0.1"
  }
  buildFeatures { compose = true }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  testOptions {
    unitTests {
      isIncludeAndroidResources = true
      all {
        it.maxHeapSize = "1500m"
        it.systemProperty("robolectric.pixelCopyRenderMode", "hardware")
      }
    }
  }
}

dependencies {
  implementation(project(":shore"))
  implementation("androidx.activity:activity-compose:1.13.1")

  testImplementation("junit:junit:4.13.2")
  testImplementation("org.robolectric:robolectric:4.18.1")
  testImplementation("androidx.test.ext:junit:1.3.0")
  testImplementation("androidx.compose.ui:ui-test-junit4:1.14.0-alpha03")
  testImplementation("io.github.takahirom.roborazzi:roborazzi:1.82.0")
  testImplementation("io.github.takahirom.roborazzi:roborazzi-compose:1.82.0")
  debugImplementation("androidx.compose.ui:ui-test-manifest:1.14.0-alpha03")
}
