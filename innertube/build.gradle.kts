plugins {
  id("org.jetbrains.kotlin.jvm")
  alias(libs.plugins.kotlin.serialization)
}

kotlin { jvmToolchain(21) }

dependencies {
  implementation(libs.ktor.client.core)
  implementation(libs.ktor.client.okhttp)
  implementation(libs.ktor.client.content.negotiation)
  implementation(libs.ktor.serialization.json)
  implementation(libs.ktor.client.encoding)
  implementation(libs.brotli)
  implementation(libs.newpipeextractor) {
    exclude(group = "com.google.protobuf", module = "protobuf-java")
  }
  implementation(libs.pipepipe.extractor) {
    exclude(group = "com.google.protobuf", module = "protobuf-java")
  }
  implementation("com.github.TeamNewPipe:nanojson:c7a6c1c08d16b6d5ecded34758e6415e07be2166")
  implementation(project(":metadata"))
  testImplementation(libs.junit)
}
