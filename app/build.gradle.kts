plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "com.vanlinux.calculadoradegastos"
    compileSdk = 35
    defaultConfig { applicationId = "com.vanlinux.calculadoradegastos"; minSdk = 25; targetSdk = 34; versionCode = 3; versionName = "0.2.1" }
    compileOptions { isCoreLibraryDesugaringEnabled = true; sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")
    testImplementation("junit:junit:4.13.2")
}
