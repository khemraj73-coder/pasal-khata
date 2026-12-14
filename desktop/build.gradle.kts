plugins { kotlin("jvm"); id("org.jetbrains.compose"); id("org.jetbrains.kotlin.plugin.compose") }
kotlin { jvmToolchain(17) }
dependencies {
 implementation(compose.desktop.currentOs)
 implementation(compose.material3)
 implementation("org.xerial:sqlite-jdbc:3.50.3.0")
 implementation("org.apache.pdfbox:pdfbox:3.0.5")
 testImplementation(kotlin("test"))
}
compose.desktop {
 application {
  mainClass = "io.github.khemraj73coder.pasalkhata.desktop.MainKt"
  nativeDistributions {
   targetFormats(org.jetbrains.compose.desktop.application.dsl.TargetFormat.Msi)
   packageName = "Pasal Khata"
   packageVersion = "0.2.0"
   vendor = "Khemraj Bhattarai"
   description = "Offline Nepali shop ledger"
   windows { menuGroup = "Pasal Khata"; shortcut = true; dirChooser = true }
  }
 }
}
