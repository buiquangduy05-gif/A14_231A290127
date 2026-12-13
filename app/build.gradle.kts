import java.util.Properties
import java.io.FileInputStream

plugins {
    alias(libs.plugins.android.application)
}

// Đọc cấu hình kho khóa từ tệp keystore.properties (đã được chặn trong .gitignore)
val khoaProps = Properties()
val khoaFile = rootProject.file("keystore.properties")
if (khoaFile.exists()) {
    FileInputStream(khoaFile).use { khoaProps.load(it) }
}

// Hỗ trợ đo kích thước APK trước/sau R8 (Bài nâng cao 2):
// Mặc định bật R8 (true). Truyền -PtatR8=true khi cần build bản đối chứng chưa rút gọn.
val batR8 = !project.hasProperty("tatR8")

android {
    namespace = "vn.edu.vhu.ltdd.a14_231a290127"
    compileSdk = 37

    defaultConfig {
        applicationId = "vn.edu.vhu.ltdd.a14_231a290127"
        minSdk = 24
        targetSdk = 35

        // versionCode: số nguyên tăng dần mỗi lần phát hành bản mới
        // versionName: chuỗi phiên bản hiển thị cho người dùng
        versionCode = 2
        versionName = "1.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            if (khoaFile.exists()) {
                storeFile = rootProject.file(khoaProps.getProperty("storeFile"))
                storePassword = khoaProps.getProperty("storePassword")
                keyAlias = khoaProps.getProperty("keyAlias")
                keyPassword = khoaProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            // Cho phép cài đặt song song cả bản debug lẫn bản release trên cùng thiết bị
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = batR8
            isShrinkResources = batR8
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (khoaFile.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.recyclerview)
    implementation(libs.coordinatorlayout)

    // Unit test JUnit chạy trên JVM máy tính
    testImplementation(libs.junit)

    // Instrumented test trên thiết bị Android
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
