plugins {
    id("com.android.application")
}

android {
    namespace = "com.thebranch.studio"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.thebranch.studio"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation("androidx.activity:activity:1.9.0")
}
