plugins { id("com.android.application"); id("org.jetbrains.kotlin.plugin.compose"); id("com.google.devtools.ksp") }
android { namespace="io.github.khemraj73coder.pasalkhata"; compileSdk=36
 defaultConfig { applicationId="io.github.khemraj73coder.pasalkhata"; minSdk=26; targetSdk=37; versionCode=3; versionName="0.3.0" }
 buildFeatures { compose=true }
}
dependencies {
 implementation(project(":core"))
 implementation("androidx.core:core-ktx:1.17.0")
 implementation("androidx.activity:activity-compose:1.12.2")
 implementation(platform("androidx.compose:compose-bom:2025.12.01"))
 implementation("androidx.compose.ui:ui"); implementation("androidx.compose.material3:material3")
 implementation("androidx.room:room-runtime:2.8.4"); implementation("androidx.room:room-ktx:2.8.4")
 ksp("androidx.room:room-compiler:2.8.4")
 implementation("androidx.work:work-runtime-ktx:2.11.0")
}
