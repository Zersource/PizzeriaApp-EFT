plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.example.pizzeriaapp.datos"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 23
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    testImplementation(libs.junit)
    api(project(":utilidades"))
    api(libs.kotlinx.coroutines.core)
}
