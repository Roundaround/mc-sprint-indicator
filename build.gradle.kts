plugins {
  id("roundalib-gradle") version "1.2.0"
}

repositories {
  maven("https://maven.shedaniel.me/")
}

val clothConfig = "me.shedaniel.cloth:cloth-config-fabric:${property("cloth_config_version")}"

dependencies {
  modCompileOnly(clothConfig) {
    exclude(group = "net.fabricmc.fabric-api")
  }
  modLocalRuntime(clothConfig) {
    exclude(group = "net.fabricmc", module = "fabric-loader")
    exclude(group = "net.fabricmc.fabric-api")
  }
}
