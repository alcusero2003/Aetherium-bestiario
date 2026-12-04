plugins {
    id("fabric-loom") version "1.9-SNAPSHOT"
    `maven-publish`
}
version = property("mod_version") as String
group = property("maven_group") as String
base { archivesName.set(property("archives_base_name") as String) }
repositories {
    maven("https://maven.fabricmc.net/")
    maven("https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/")
}
dependencies {
    minecraft("com.mojang:minecraft:${property("minecraft_version")}")
    mappings("net.fabricmc:yarn:${property("yarn_mappings")}:v2")
    modImplementation("net.fabricmc:fabric-loader:${property("loader_version")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")
    modImplementation("software.bernie.geckolib:geckolib-fabric-1.21.4:${property("geckolib_version")}")
}
java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
    withSourcesJar()
}
tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("fabric.mod.json") { expand("version" to project.version) }

    // Keep the source art in the shared repository asset library while packaging
    // GeckoLib's runtime resource paths into the Fabric client jar.
    from(rootProject.file("../../assets/textures/entity/jade_whisperfox.png")) {
        into("assets/aetherium_bestiary/textures/entity")
    }
}
tasks.withType<JavaCompile>().configureEach {
    options.release.set(21)
    options.encoding = "UTF-8"
}
