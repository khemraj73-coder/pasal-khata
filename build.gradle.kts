plugins {
 id("com.android.application") version "9.4.0" apply false
 id("org.jetbrains.kotlin.jvm") version "2.2.10" apply false
 id("org.jetbrains.kotlin.plugin.compose") version "2.2.10" apply false
 id("com.google.devtools.ksp") version "2.2.10-2.0.2" apply false
 id("org.jetbrains.compose") version "1.9.2" apply false
 id("org.jetbrains.kotlin.multiplatform") version "2.2.10" apply false
}

group = "com.pasalkhata"
version {
    major = 2
    minor = 0
    patch = 0
}

repositories {
    google()
    mavenCentral()
    maven { url = uri("https://maven.pkg.jetbrains.space/public/p/compose/dev") }
}
