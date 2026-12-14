pluginManagement {
    repositories {
        maven("https://maven.aliyun.com/repository/gradle-plugin")
        maven("https://maven.aliyun.com/repository/google")
        maven("https://maven.aliyun.com/repository/central")
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven(url = "file:///root/workspace/1dm/patched-repo") {
            content {
                includeGroup("top.yukonga.miuix.kmp")
                includeGroup("io.github.itoseo")
                includeGroup("androidx.compose.ui")
                includeGroup("androidx.compose.foundation")
                includeGroup("androidx.compose.animation")
                includeGroup("androidx.compose.runtime")
                includeGroup("androidx.core")
            }
        }
        maven("https://maven.aliyun.com/repository/google")
        maven("https://maven.aliyun.com/repository/central")
    }
}

rootProject.name = "idmtheme"
include(":app")
