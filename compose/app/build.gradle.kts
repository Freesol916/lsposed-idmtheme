plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
}

android {
    namespace = "io.github.freesol916.idmtheme"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.freesol916.idmtheme"
        minSdk = 29
        targetSdk = 34
        versionCode = 5
        versionName = "1.3.0"
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }

    packaging {
        resources {
            excludes += setOf(
                "/META-INF/{AL2.0,LGPL2.1}",
                "META-INF/DEPENDENCIES",
                "META-INF/LICENSE*",
                "META-INF/NOTICE*",
                "META-INF/*.kotlin_module"
            )
        }
    }

    signingConfigs {
        create("dsh") {
            storeFile = file("/root/workspace/1dm/build/dsh.jks")
            storePassword = "dshmodule"
            keyAlias = "dsh"
            keyPassword = "dshmodule"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("dsh")
        }
    }
}

configurations.configureEach {
    // COUI-Kit 17.x 依赖 Compose 1.13，全部对齐到同一版本
    resolutionStrategy.eachDependency {
        val forced = setOf(
            "androidx.compose.ui",
            "androidx.compose.foundation",
            "androidx.compose.animation",
            "androidx.compose.runtime",
        )
        if (requested.group in forced) {
            useVersion("1.13.0")
        }
        if (requested.group == "androidx.core" && requested.name in setOf("core", "core-ktx")) {
            useVersion("1.19.0")
        }
        if (requested.group == "androidx.lifecycle" && requested.name == "lifecycle-runtime-compose") {
            useVersion("2.10.0")
        }
    }
}

dependencies {
    compileOnly(files("/root/workspace/1dm/libs/libxposed-api.jar"))
    implementation("top.yukonga.miuix.kmp:miuix-ui:0.9.0")
    implementation("io.github.itoseo:coui:17.0.1")
    // COUI-Kit 运行时依赖（原 POM 里声明，本地精简 POM 未带）
    implementation("androidx.dynamicanimation:dynamicanimation:1.1.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.10.0")
    implementation("androidx.compose.material:material-icons-core:1.7.8")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation(compose.runtime)
    implementation(compose.foundation)
    implementation(compose.ui)
}
