plugins {
    id("net.minecraftforge.gradle") version "7.0.41"
}

version = "${property("mod_version")}-${sc.current.version}-forge"
base.archivesName = "tradeview"

val sourceVersion = findProperty("source_version") ?: sc.current.version

// 26.4 has its own loader-independent tree (src/common-26.4) and Forge entrypoints (src/forge-26.4).
// 26.2/26.3 and older still build as standalone projects in versions/<minecraft>-forge.
val commonSources = rootProject.file("src/common-$sourceVersion")
val forgeSources = rootProject.file("src/forge-$sourceVersion")
val mixinConfig = "tradeview-$sourceVersion.mixins.json"

sourceSets.main {
    java.srcDirs(commonSources.resolve("java"), forgeSources.resolve("java"))
    resources.srcDirs(rootProject.file("src/common/resources"), commonSources.resolve("resources"),
        forgeSources.resolve("resources"))
}

minecraft {
    runs {
        configureEach {
            workingDir = layout.projectDirectory.dir("run")
            systemProperty("eventbus.api.strictRuntimeChecks", "true")
            // The MixinConfigs manifest entry only applies to the built JAR, not to the dev class directories.
            args("--mixin.config=$mixinConfig")
        }
        register("client")
        register("server") { args("--nogui") }
    }
}

repositories {
    minecraft.mavenizer(this)
    maven(fg.forgeMaven)
    maven(fg.minecraftLibsMaven)
    mavenCentral()
}

dependencies {
    implementation(minecraft.dependency("net.minecraftforge:forge:${sc.current.version}-${property("forge_version")}"))
    annotationProcessor("net.minecraftforge:eventbus-validator:${property("eventbus_validator_version")}")
}

tasks.processResources {
    val forgeVersion = (project.findProperty("forge_min") ?: project.property("forge_version")).toString()
    val props = mapOf(
        "version" to project.version.toString(),
        "forge_version" to forgeVersion,
        "forge_major" to forgeVersion.substringBefore('.'),
        "minecraft_range" to project.property("minecraft_range").toString(),
        "pack_format" to project.property("pack_format").toString()
    )
    props.forEach { (key, value) -> inputs.property(key, value) }
    filesMatching(listOf("META-INF/mods.toml", "pack.mcmeta")) { expand(props) }
    // The shared mixin config targets the 26.2/26.3 classes; 26.4 brings its own.
    exclude("tradeview.mixins.json")
    // Forge ships Mixin 0.8.7, which only knows compatibility levels up to JAVA_21 and asks for a minVersion.
    filesMatching(mixinConfig) {
        filter { line ->
            line.replace("\"JAVA_25\"", "\"JAVA_21\"")
                .replace("\"required\": true,", "\"required\": true, \"minVersion\": \"0.8\",")
        }
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 25
    options.encoding = "UTF-8"
}
java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
    withSourcesJar()
}
tasks.withType<Jar>().configureEach {
    manifest.attributes("MixinConfigs" to mixinConfig)
    from(rootProject.file("LICENSE")) { rename { "LICENSE_${base.archivesName.get()}" } }
}
