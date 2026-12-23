import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val versionProps = Properties().apply {
    rootProject.file("version.properties").inputStream().use { load(it) }
}
val dshVersionName = versionProps.getProperty("VERSION_NAME", "0.0.0")
val dshVersionCode = versionProps.getProperty("VERSION_CODE", "1").toInt()

// 一步一版本：每个发布步骤只推一个 tag；GitHub Release 的 latest/download 地址保持稳定。
val updateManifestUrl = (project.findProperty("updateManifestUrl") as String?)
    ?: "https://github.com/ctomall/dsh-web-native/releases/latest/download/update.json"
val releasesUrl = (project.findProperty("releasesUrl") as String?)
    ?: "https://github.com/ctomall/dsh-web-native/releases"

val signingPropsFile = rootProject.file("signing/keystore.properties")
val signingProps = Properties().apply {
    if (signingPropsFile.isFile) signingPropsFile.inputStream().use { load(it) }
}
val keystorePath = System.getenv("DSH_WEB_KEYSTORE_PATH") ?: signingProps.getProperty("KEYSTORE_PATH")
val keystoreFile = keystorePath?.let { rootProject.file(it) }
val hasReleaseKey = keystoreFile?.isFile == true

android {
    namespace = "dev.dsh.webnative"
    compileSdk = 36

    defaultConfig {
        applicationId = "dev.dsh.webnative"
        minSdk = 26
        targetSdk = 36
        versionCode = dshVersionCode
        versionName = dshVersionName
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables { useSupportLibrary = true }
        buildConfigField("String", "UPDATE_MANIFEST_URL", "\"$updateManifestUrl\"")
        buildConfigField("String", "RELEASES_URL", "\"$releasesUrl\"")
    }

    signingConfigs {
        create("release") {
            if (hasReleaseKey) {
                storeFile = keystoreFile
                storePassword = System.getenv("DSH_WEB_KEYSTORE_PASSWORD") ?: signingProps.getProperty("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("DSH_WEB_KEY_ALIAS") ?: signingProps.getProperty("KEY_ALIAS")
                keyPassword = System.getenv("DSH_WEB_KEY_PASSWORD") ?: signingProps.getProperty("KEY_PASSWORD")
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            if (hasReleaseKey) signingConfig = signingConfigs.getByName("release")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        getByName("debug") {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        resources.excludes += setOf("/META-INF/{AL2.0,LGPL2.1}")
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.caverock:androidsvg-aar:1.4")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

  testImplementation("junit:junit:4.13.2")
  testImplementation("org.json:json:20231013")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.12.01"))
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
}
