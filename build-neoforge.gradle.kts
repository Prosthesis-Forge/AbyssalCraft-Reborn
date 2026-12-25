// Shared script of the NeoForge nodes: ModStitch + ModDevGradle. The Forge node uses build.gradle.kts.
buildscript {
    // ModStitch 0.8.5 brings a ModDevGradle that does not know the libraries of Minecraft 26.4.
    dependencies { classpath("net.neoforged:moddev-gradle:2.0.151") }
}
plugins {
    id("dev.isxander.modstitch.base") version "0.8.5"
}

fun prop(name: String): String = project.property(name).toString()
fun optionalProp(name: String): String? = project.findProperty(name)?.toString()

val modId = prop("mod.id")
val mcVersion = prop("deps.minecraft")
// The name must differ from the moddevgradle receiver property, or it resolves to itself.
val targetNeoForgeVersion = prop("deps.neoforge")
val nodeName = stonecutter.current.project
// The game test scripts ask for an isolated run directory, relative to the repository root.
val runDirectory = providers.gradleProperty("abyssalcraft.runDir").getOrElse("run/$nodeName")
val targetJavaVersion = if (stonecutter.current.parsed >= "26.1") 25 else 21
val artifactVersion = "${prop("mod.version")}+$mcVersion"
// 1.21.4+ splits datagen into clientData / serverData run types.
val splitDatagen = stonecutter.current.parsed >= "1.21.4"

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

// Plain JUnit tests need the game classes; ModDevGradle only puts them on main.
sourceSets.test {
    compileClasspath += sourceSets.main.get().compileClasspath
    runtimeClasspath += sourceSets.main.get().runtimeClasspath
}

modstitch {
    minecraftVersion = mcVersion
    javaVersion = targetJavaVersion

    metadata {
        modId = prop("mod.id")
        modName = prop("mod.name")
        modVersion = artifactVersion
        modGroup = prop("mod.group")
        modAuthor = prop("mod.authors")
        modDescription = prop("mod.description")
        modLicense = prop("mod.license")
    }

    moddevgradle {
        neoForgeVersion = targetNeoForgeVersion
        defaultRuns()

        configureNeoForge {
            mods.configureEach { sourceSet(generated) }
            runs {
                register("data") {
                    if (splitDatagen) clientData() else data()
                    ideName = "Minecraft Data ($nodeName)"
                    programArguments.addAll("--all", "--mod", modId, "--output", generatedResources.absolutePath)
                    systemProperty("abyssalcraft.resources", handWrittenResources.absolutePath)
                }
                configureEach {
                    gameDirectory = rootProject.file(runDirectory)
                }
            }
        }
    }
}

base.archivesName = "$modId-neoforge"

/** The members of pack.mcmeta that name the format: one number up to 64, a range of formats for Minecraft 1.21.9 and later. */
fun packFormat(format: Int): String =
    if (format <= 64) "\"pack_format\": $format" else "\"min_format\": $format,\n    \"max_format\": $format"

/** The mods that this one needs, as far as they exist for the Minecraft version of the node. */
fun libraries(): String = listOf("terrablender", "patchouli", "geckolib")
    .filter { optionalProp("vers.$it") != null }
    .joinToString("") {
        "\n\n[[dependencies.$modId]]\nmodId = \"$it\"\ntype = \"required\"\n" +
            "versionRange = \"${prop("vers.$it")}\"\nordering = \"AFTER\"\nside = \"BOTH\""
    }

// ModStitch adds the repository of Modrinth.
repositories {
    mavenCentral()
    maven("https://maven.minecraftforge.net/")
    maven("https://maven.blamejared.com/")
    maven("https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/")
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:${prop("test.junit")}"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    // NeoForge mod jars are Mojang-named: plain configurations, no remapping.
    implementation(prop("deps.terrablender"))
    optionalProp("deps.patchouli")?.let { implementation(it) }
    implementation(prop("deps.geckolib"))

    // JEI is optional: compile against the API, run the full mod in dev.
    compileOnly("mezz.jei:jei-$mcVersion-common-api:${prop("deps.jei")}")
    compileOnly("mezz.jei:jei-$mcVersion-neoforge-api:${prop("deps.jei")}")
    runtimeOnly("mezz.jei:jei-$mcVersion-neoforge:${prop("deps.jei")}") { isTransitive = false }
    optionalProp("deps.mezzconfig")?.let { runtimeOnly(it) }
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(targetJavaVersion)
}

apply(from = rootProject.file("scripts/audits.gradle.kts"))

tasks {
    withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release = targetJavaVersion
        dependsOn("stonecutterGenerate")
    }

    // Where Patchouli has no release, everything that needs it stays out: the packages called "patchouli" and
    // their mixins.
    if (optionalProp("deps.patchouli") == null) {
        compileJava { exclude("**/patchouli/**") }
        processResources {
            filesMatching("$modId.mixins.json") { filter { line -> line.takeUnless { "patchouli" in it } } }
        }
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
            "libraries" to libraries(),
            "packFormat" to packFormat(prop("vers.packFormat").toInt()),
        )
        inputs.properties(props)
        filteringCharset = "UTF-8"
        filesMatching(listOf("META-INF/neoforge.mods.toml", "pack.mcmeta")) { expand(props) }
        exclude("META-INF/mods.toml")

        // The hand-written files have the form of 1.21.1. Where a later version reads another one, the data run
        // has converted the file, and the result replaces the source.
        inputs.files(fileTree(generatedResources) { include("data/$modId/**") }).withPropertyName("converted")
        exclude { !it.isDirectory && generatedResources.resolve(it.path).isFile }
        if (stonecutter.current.parsed >= "26.4") {
            // The converted files stand in worldgen/feature and worldgen/carver.
            exclude("data/$modId/worldgen/configured_*/**")
        }
        if (stonecutter.current.parsed >= "26.1") {
            includeEmptyDirs = false
            eachFile {
                path = path.replace("assets/$modId/geo/", "assets/$modId/geckolib/models/")
                    .replace("assets/$modId/animations/", "assets/$modId/geckolib/animations/")
                    .replace(Regex("textures/models/armor/(\\w+)_layer_1\\.png$"), "textures/entity/equipment/humanoid/$1.png")
                    .replace(Regex("textures/models/armor/(\\w+)_layer_2\\.png$"), "textures/entity/equipment/humanoid_leggings/$1.png")
            }
        }
    }

    // ModStitch always rewrites the processed neoforge.mods.toml, which makes every build copy all resources
    // again. The mixin config is listed in the file itself, so the task has nothing to add.
    withType<dev.isxander.modstitch.base.AppendModMetadataTask>().configureEach {
        onlyIf("ModStitch has mixin configs or class tweakers to append") {
            mixins.get().isNotEmpty() || classTweakers.get().isNotEmpty()
        }
    }

    // Nothing to process: the output is the data generation folder itself.
    named("processGeneratedResources") { enabled = false }

    jar {
        from(generatedResources) { exclude(".cache/**") }
        from(rootProject.file("LICENSE")) { rename { "LICENSE_$modId" } }
    }
}
