// Central node script: the Forge node, built with Architectury Loom.
// The NeoForge nodes use build-neoforge.gradle.kts (see settings.gradle.kts).
plugins {
    id("dev.architectury.loom") version "1.11.458"
}

fun prop(name: String): String = project.property(name).toString()

val modId = prop("mod.id")
val loader = prop("loom.platform")
val mcVersion = prop("deps.minecraft")
val nodeName = stonecutter.current.project
// The game test scripts ask for an isolated run directory, relative to the repository root.
val runDirectory = providers.gradleProperty("abyssalcraft.runDir").getOrElse("run/$nodeName")
val javaVersion = 17
val artifactVersion = "${prop("mod.version")}+$mcVersion"

group = prop("mod.group")
version = artifactVersion
base.archivesName = "$modId-$loader"

// Resources carry no Stonecutter conditions: every node reads them in place, only Java is preprocessed.
val handWrittenResources = rootProject.file("src/main/resources")
val stonecutterResources = layout.buildDirectory.dir("generated/stonecutter/main/resources").get().asFile
sourceSets.main {
    resources.setSrcDirs(resources.srcDirs.map { if (it == stonecutterResources) handWrittenResources else it })
}
tasks.named<Sync>("stonecutterGenerate") { exclude("resources/**") }

// Each node has its own generated data, because its form differs between Minecraft versions. A source set without
// sources, whose resource output is the folder itself, joins the mod: the dev runs read the files where they lie.
val generatedResources = file("src/generated/resources")
val generated: SourceSet = sourceSets.create("generated") {
    java.setSrcDirs(listOf<File>())
    resources.setSrcDirs(listOf<File>())
    output.setResourcesDir(generatedResources)
}

loom {
    silentMojangMappingsLicense()
    mixin {
        useLegacyMixinAp = true
        defaultRefmapName = "$modId.refmap.json"
    }
    // Loom has a mod for the main source set already; a second one with the same classes would hide this data.
    mods.named("main") { sourceSet(generated) }
    // Loom's Forge runs do not read [[mixins]] from mods.toml: register the config here.
    forge { mixinConfig("$modId.mixins.json") }

    runs {
        create("data") {
            data()
            programArgs("--all", "--mod", modId, "--output", generatedResources.absolutePath)
            property("abyssalcraft.resources", handWrittenResources.absolutePath)
        }
        configureEach {
            runDir("../../$runDirectory")
            ideConfigGenerated(stonecutter.current.isActive)
        }
    }
}

repositories {
    mavenCentral()
    maven("https://maven.minecraftforge.net/")
    maven("https://maven.neoforged.net/releases/")
    maven("https://maven.blamejared.com/")
    maven("https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/")
}

dependencies {
    minecraft("com.mojang:minecraft:$mcVersion")
    mappings(loom.officialMojangMappings())
    "forge"("net.minecraftforge:forge:$mcVersion-${prop("deps.forge")}")

    testImplementation(platform("org.junit:junit-bom:${prop("test.junit")}"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    // Forge mod jars are SRG-named: always use Loom's mod* configurations so they get remapped.
    "modImplementation"(prop("deps.terrablender"))
    "modImplementation"(prop("deps.patchouli"))
    "modImplementation"(prop("deps.geckolib"))
    // GeckoLib 4.8 jar-in-jars its math library, which Forge's locator skips in a dev launch.
    "forgeRuntimeLibrary"("com.eliotlash.mclib:mclib:20")

    // JEI is optional: compile against the API, run the full mod in dev.
    "modCompileOnly"("mezz.jei:jei-$mcVersion-common-api:${prop("deps.jei")}")
    "modCompileOnly"("mezz.jei:jei-$mcVersion-$loader-api:${prop("deps.jei")}")
    "modLocalRuntime"("mezz.jei:jei-$mcVersion-$loader:${prop("deps.jei")}")
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(javaVersion)
}

apply(from = rootProject.file("scripts/audits.gradle.kts"))

tasks {
    // Build from Stonecutter-preprocessed sources. Loom registers createMinecraftArtifacts lazily.
    configureEach { if (name == "createMinecraftArtifacts") dependsOn("stonecutterGenerate") }

    withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release = javaVersion
        dependsOn("stonecutterGenerate")
    }

    test {
        useJUnitPlatform()
    }

    processResources {
        val props = mapOf(
            "id" to modId,
            "name" to prop("mod.name"),
            "version" to artifactVersion,
            "authors" to prop("mod.authors"),
            "description" to prop("mod.description"),
            "license" to prop("mod.license"),
            "loaderRange" to prop("vers.loaderRange"),
            "loaderDepRange" to prop("vers.loaderDepRange"),
            "minecraftRange" to prop("vers.minecraftRange"),
            "terrablenderRange" to prop("vers.terrablender"),
            "patchouliRange" to prop("vers.patchouli"),
            "geckolibRange" to prop("vers.geckolib"),
            "packFormat" to "\"pack_format\": ${prop("vers.packFormat")}",
        )
        inputs.properties(props)
        filteringCharset = "UTF-8"
        filesMatching(listOf("META-INF/mods.toml", "pack.mcmeta")) { expand(props) }
        filesMatching("assets/$modId/models/item/*.json") {
            filter { line -> line.replace("__LOADER__", loader) }
        }
        exclude("META-INF/neoforge.mods.toml")
        // The sources use the folder names of 1.21; 1.20.1 has other ones.
        eachFile {
            path = path.replace(Regex("^(data/[^/]+)/(structure|loot_table|tags/block|tags/entity_type)/"), "$1/$2s/")
        }
        includeEmptyDirs = false
    }

    // Nothing to process: the output is the data generation folder itself.
    named("processGeneratedResources") { enabled = false }

    jar {
        from(generatedResources) { exclude(".cache/**") }
        from(rootProject.file("LICENSE")) { rename { "LICENSE_$modId" } }
        manifest.attributes("MixinConfigs" to "$modId.mixins.json")
    }
}
