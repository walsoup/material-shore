plugins {
  id("com.android.library")
  id("org.jetbrains.kotlin.plugin.compose")
}

android {
  namespace = "com.seaglass.shore"
  compileSdk { version = release(37) { minorApiLevel = 2 } }
  defaultConfig { minSdk = 26 }
  buildFeatures { compose = true }
  testOptions { unitTests { isIncludeAndroidResources = true } }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
}

dependencies {
  api("androidx.compose.material3:material3:1.6.0-alpha03")
  api("androidx.compose.foundation:foundation:1.14.0-alpha03")
  api("androidx.compose.ui:ui:1.14.0-alpha03")
  api("androidx.graphics:graphics-shapes:1.1.0")

  testImplementation("junit:junit:4.13.2")
  testImplementation("org.robolectric:robolectric:4.18.1")
}
