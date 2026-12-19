plugins {
    id("dev.kikugie.loom-back-compat")
}

version = "${property("mod_version")}-${sc.current.version}-fabric"
base.archivesName = "tradeview"

val sourceVersion = findProperty("source_version") ?: sc.current.version

// Versions whose APIs differ from the shared 26.2/26.3 sources (26.4) bring their own trees in
// src/common-<minecraft>, src/fabric-<minecraft> and src/gametest-<minecraft>.
fun versioned(name: String) = rootProject.file("src/$name-$sourceVersion").takeIf { it.isDirectory }
    ?: rootProject.file("src/$name")
val commonSources = versioned("common")
val fabricSources = versioned("fabric")
val gameTestSources = versioned("gametest")
// Only a versioned common tree has resources of its own (its mixin config).
val versionedCommonResources = rootProject.file("src/common-$sourceVersion/resources").takeIf { it.isDirectory }

sourceSets.main {
    java.srcDirs(commonSources.resolve("java"), fabricSources.resolve("java"))
    resources.srcDirs(rootProject.file("src/common/resources"), fabricSources.resolve("resources"))
    versionedCommonResources?.let { resources.srcDir(it) }
}

repositories {
    maven("https://maven.terraformersmc.com/")
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    loomx.applyMojangMappings()
    modImplementation("net.fabricmc:fabric-loader:${property("fabric_loader_version")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")
    modCompileOnly("com.terraformersmc:modmenu:${property("modmenu_version")}")

    if (hasProperty("tradeCyclingJar")) modRuntimeOnly(files(property("tradeCyclingJar")))
    if (hasProperty("testHeroOfVillagePlus")) {
        modRuntimeOnly(files(rootProject.file("build/compat/HotVP-fabric-${sc.current.version}.jar")))
        modRuntimeOnly(files(rootProject.file("build/compat/cloth-config-${sc.current.version}.jar")))
    }
    if (hasProperty("testModMenu") || hasProperty("withModMenu"))
        modRuntimeOnly("com.terraformersmc:modmenu:${property("modmenu_version")}")
}

fabricApi {
    configureTests {
        createSourceSet = true
        modId = "tradeview-test"
        enableGameTests = true
        enableClientGameTests = true
        eula = true
    }
}
// Optional graphics backend for client gametests, e.g. -PgraphicsBackend=opengl where Vulkan is unstable.
findProperty("graphicsBackend")?.let { backend ->
    loom.runs.matching { it.name == "clientGameTest" }.configureEach {
        programArg("--graphicsBackend")
        programArg(backend.toString())
    }
}
sourceSets.named("gametest") {
    java.setSrcDirs(listOf(gameTestSources.resolve("java")))
    resources.setSrcDirs(listOf(gameTestSources.resolve("resources")))
}

tasks.processResources {
    val props = mapOf(
        "version" to project.version.toString(),
        "minecraft_version" to (project.findProperty("minecraft_range") ?: sc.current.version),
        "loader_version" to project.property("fabric_loader_version").toString()
    )
    props.forEach { (key, value) -> inputs.property(key, value) }
    filesMatching("fabric.mod.json") { expand(props) }
    // A versioned common tree brings its own mixin config instead of the shared one.
    if (versionedCommonResources != null) exclude("tradeview.mixins.json")
}

tasks.withType<JavaCompile>().configureEach { options.release = 25 }
java {
    withSourcesJar()
    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = JavaVersion.VERSION_25
}
tasks.withType<Jar>().configureEach {
    from(rootProject.file("LICENSE")) { rename { "LICENSE_${base.archivesName.get()}" } }
}
