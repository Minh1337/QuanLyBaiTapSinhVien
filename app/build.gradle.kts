import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

val cauHinhMay = Properties()
val noiDungCauHinhMay = providers.fileContents(rootProject.layout.projectDirectory.file("local.properties")).asText.orNull
if (noiDungCauHinhMay != null) {
    noiDungCauHinhMay.reader().use { cauHinhMay.load(it) }
}
val matKhauUngDung = cauHinhMay.getProperty("gmailAppPassword", "").filterNot { it.isWhitespace() }
val matKhauDaEscape = matKhauUngDung.replace("\\", "\\\\").replace("\"", "\\\"")

android {
    namespace = "com.example.quanlybaitapsinhvien"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.quanlybaitapsinhvien"
        minSdk = 24
        targetSdk = 37
        versionCode = 5
        versionName = "1.4"
        buildConfigField("String", "GMAIL_APP_PASSWORD", "\"$matKhauDaEscape\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    buildFeatures { buildConfig = true }
    packaging {
        resources.excludes += setOf("META-INF/NOTICE.md", "META-INF/LICENSE.md")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation("com.sun.mail:android-mail:1.6.8")
    implementation("com.sun.mail:android-activation:1.6.8")
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}
