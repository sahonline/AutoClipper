// Plugin versions are declared here once and applied in :app.
// Baseline yang sama seperti AgentKantor (CI hijau run #25):
// AGP 8.13.2, Gradle 8.13, Kotlin 2.2.10, JDK 17, SDK 36.
plugins {
    id("com.android.application") version "8.13.2" apply false
    id("org.jetbrains.kotlin.android") version "2.2.10" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.10" apply false
}
