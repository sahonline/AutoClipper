pluginManagement {
    repositories {
        google {
            content {
                // Pelajaran dari AgentKantor CI run #24:
                // grup polos "com.android" harus disertakan eksplisit.
                // Regex "com\\.android\\..*" butuh sub-package, jadi
                // TIDAK cocok untuk "com.android" polos.
                // AGP 8.13.2 butuh com.android:signflinger dan
                // com.android:zipflinger dari grup polos itu.
                includeGroup("com.android")
                includeGroupByRegex("com\\.android\\..*")
                includeGroup("com.google")
                includeGroupByRegex("com\\.google\\..*")
                includeGroup("androidx")
                includeGroupByRegex("androidx\\..*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "AutoClipper"
include(":app")
