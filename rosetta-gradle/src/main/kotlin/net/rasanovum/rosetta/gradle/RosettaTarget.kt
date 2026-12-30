package net.rasanovum.rosetta.gradle

import net.fabricmc.loom.api.LoomGradleExtensionAPI
import net.neoforged.moddevgradle.dsl.ModDevExtension
import net.neoforged.moddevgradle.dsl.NeoForgeExtension
import net.neoforged.moddevgradle.legacyforge.dsl.LegacyForgeExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.api.plugins.BasePluginExtension
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.kotlin.dsl.*
import org.gradle.jvm.toolchain.JavaLanguageVersion
import java.util.Properties

class RosettaModPlugin : Plugin<Project> {
    override fun apply(project: Project) = RosettaTarget(project, false).configure()
}

class RosettaLibraryPlugin : Plugin<Project> {
    override fun apply(project: Project) = RosettaTarget(project, true).configure()
}

class RosettaTarget internal constructor(internal val project: Project, internal val library: Boolean) {
    val loader = project.name.substringAfterLast('-')
    val fabric = loader == "fabric"
    val forge = loader == "forge"
    val minecraft = project.name.substringBeforeLast('-')
    val modern = minecraft.startsWith("26.")
    val legacyFabric = fabric && !modern
    val module = if (library) project.parent!!.name else project.name
    val modId = if (library) module.replace('-', '_') else required("mod.id")
    val metadata = mutableMapOf<String, String>()
    private val bundleScope = if (fabric) "include" else "jarJar"
    internal val published = mutableListOf<PublishedDependency>()

    fun optional(key: String) = project.findProperty(key)?.toString()?.takeUnless { it == "[VERSIONED]" }
    fun required(key: String) = requireNotNull(optional(key)) { "Missing $key in ${project.path}" }

    internal fun configure() = with(project) {
        extensions.add("rosetta", this@RosettaTarget)
        if (library) {
            for (file in listOf(parent!!.file("gradle.properties"), rootProject.file("versions/$name/gradle.properties"))) {
                file.inputStream().use { Properties().apply { load(it) } }.forEach { k, v -> extra[k.toString()] = v }
            }
            pluginManager.apply("java-library")
            pluginManager.apply("maven-publish")
            pluginManager.apply(RosettaPackMetadataPlugin::class.java)
        }
        require(required("deps.minecraft") == minecraft) { "Expected $minecraft for $path" }
        pluginManager.apply(when (loader) {
            "fabric" -> "fabric-loom"
            "forge" -> "net.neoforged.moddev.legacyforge"
            "neoforge" -> "net.neoforged.moddev"
            else -> error("Unsupported loader $loader")
        })
        pluginManager.apply(RosettaReleasePlugin::class.java)
        if (library) {
            group = libraryGroup(module)
            version = libraryVersion(module)
        } else version = "${required("mod.version")}+$name"
        extensions.getByType<BasePluginExtension>().archivesName.set(if (library) libraryArtifact(module) else modId)
        val javaVersion = optional("java_version")?.toInt() ?: when {
            modern -> 25
            minecraft.startsWith("1.21.") -> 21
            else -> 17
        }
        extensions.configure<JavaPluginExtension> {
            if (library || modern) toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))
            sourceCompatibility = JavaVersion.toVersion(javaVersion)
            targetCompatibility = JavaVersion.toVersion(javaVersion)
            withSourcesJar()
            if (library && forge) sourceSets.named("main") { resources.srcDir(project.parent!!.file("src/forge/resources")) }
        }
        tasks.withType<JavaCompile>().configureEach {
            options.encoding = "UTF-8"
            options.release.set(javaVersion)
        }
        repositories.mavenCentral()
        repositories.maven("https://maven.parchmentmc.org")
        rosettaRepository()
        if (fabric) configureLoom() else configureModDev()
        configureMetadata(javaVersion)
        if (library) configureLibrary()
    }

    private fun configureLoom() = with(project) {
        val loom = extensions.getByType<LoomGradleExtensionAPI>()
        dependencies.add("minecraft", "com.mojang:minecraft:$minecraft")
        if (modern) loom.enableTransitiveAccessWideners.set(false)
        else dependencies.add("mappings", loom.officialMojangMappings())
        implementation("net.fabricmc:fabric-loader:${required("deps.fabric_loader")}")
        implementation("net.fabricmc.fabric-api:fabric-api:${required("deps.fabric_api")}")
    }

    private fun configureModDev() = with(project) {
        val dev: ModDevExtension = if (forge) extensions.getByType<LegacyForgeExtension>().apply {
            setVersion("$minecraft-${required("deps.forge_version")}")
        } else extensions.getByType<NeoForgeExtension>().apply {
            setVersion(required("deps.neoforge_version"))
        }
        optional("deps.parchment")?.let {
            dev.parchment.minecraftVersion.set(minecraft)
            dev.parchment.mappingsVersion.set(it)
        }
        val main = extensions.getByType<JavaPluginExtension>().sourceSets.getByName("main")
        dev.mods.register(modId) { sourceSet(main) }
    }

    fun runs(data: Boolean = false, separateDirectories: Boolean = true): Unit = with(project) {
        if (fabric) {
            extensions.getByType<LoomGradleExtensionAPI>().runs.apply {
                all { vmArg("-Dsodium.checks.issue2561=false") }
                named("client") {
                    programArg("--username=Dev")
                    if (separateDirectories) runDir("run/client")
                }
                if (separateDirectories) named("server") { runDir("run/server") }
            }
        } else {
            val runs = extensions.getByType<ModDevExtension>().runs
            if (separateDirectories) runs.configureEach { gameDirectory.set(file("run/$name")) }
            runs.register("client") { client() }
            runs.register("server") { server() }
            if (data) runs.register("data") {
                if (modern) clientData() else data()
                if (forge) programArguments.addAll("--mod", modId, "--all", "--output", file("src/generated/resources").absolutePath,
                    "--existing", file("src/main/resources").absolutePath)
            }
        }
    }

    fun forgeMixins(vararg configs: String) {
        if (forge) project.extensions.getByType<RosettaRelease>().forgeMixins(modId, *configs)
    }

    fun shaders(manifest: String, legacyNamespace: String? = null) = with(project) {
        extra["rosetta.shaders.manifest"] = manifest
        if (legacyNamespace != null) extra["rosetta.shaders.legacyNamespace"] = legacyNamespace
        pluginManager.apply(RosettaShadersPlugin::class.java)
    }

    private fun scope(name: String) = if (forge || legacyFabric) "mod" + name.replaceFirstChar(Char::uppercase) else name
    fun implementation(notation: String) = project.dependencies.add(scope("implementation"), notation)
    fun compileOnly(notation: String) = project.dependencies.add(scope("compileOnly"), notation)
    fun runtimeOnly(notation: String) = project.dependencies.add(scope("runtimeOnly"), notation)

    fun modules(vararg names: String, api: Boolean = false) {
        require(!api || library) { "Only libraries expose API dependencies" }
        val scope = scope(if (api) "api" else "implementation")
        for (name in names) {
            val artifact = if (name == "core") "rosetta" else "rosetta-$name"
            val version = moduleVersion(name)
            val coordinate = "net.rasanovum.rosetta:$artifact-${project.name}:$version"
            val dep = project.dependencies.add(scope, coordinate)!!
            if (library) published.add(PublishedDependency(coordinate))
            else project.dependencies.add(bundleScope, dep)
            if (name == "config" && forge) project.dependencies.add(scope, "net.rasanovum.rosetta:midnightlib-${project.name}:$version")
            if (name == "core" && legacyFabric && !library) runtimeOnly("me.lucko:fabric-permissions-api:0.3.1")
        }
    }

    internal fun moduleVersion(name: String): String {
        val key = name.removeSuffix("-sync").replace('-', '_')
        return optional("deps.rosetta_$key") ?: required("deps.rosetta")
    }

    fun publishing(beta: Boolean = false, modrinth: List<String> = emptyList(), curseforge: List<String>? = null) =
        configurePublishing(beta, modrinth, curseforge)

    fun runtimeLibrary(coordinate: String) {
        project.dependencies.add("implementation", coordinate)
        published.add(PublishedDependency(coordinate, "runtime"))
    }

    private fun libraryGroup(module: String) = "net.rasanovum.${module.replace("-", "")}"
    internal fun libraryArtifact(module: String) = "$module-${project.name}"
    private fun libraryCapability(module: String) = "${libraryGroup(module)}:${libraryArtifact(module)}"

    private fun libraryVersion(module: String): String {
        val override = project.providers.gradleProperty("${module.replace('-', '_')}_version")
        return override.orNull ?: project.project(":$module").file("gradle.properties").inputStream().use {
            Properties().apply { load(it) }.getProperty("mod.version") ?: error("Missing mod.version for $module")
        }
    }

    fun libraryDependency(module: String) {
        val version = libraryVersion(module)
        project.dependencies.add("implementation", projectDependency(module))
        published.add(PublishedDependency("${libraryCapability(module)}:$version"))
    }

    fun projectDependency(module: String, named: Boolean = legacyFabric): ProjectDependency {
        val path = ":$module:${project.name}"
        val target = project.dependencies.project(mapOf("path" to path)) as ProjectDependency
        if (named) target.targetConfiguration = "namedElements"
        return target
    }

    fun bundleProjects(vararg names: String) = with(project) {
        for (module in names) {
            dependencies.add("implementation", projectDependency(module))
            val target = projectDependency(module, named = false)
            if (!fabric) target.capabilities { requireCapability(libraryCapability(module)) }
            dependencies.add(bundleScope, target)
        }
    }

    fun bundleJava(coordinate: String) = with(project) {
        dependencies.add(bundleScope, dependencies.add("implementation", coordinate)!!)
        if (!fabric && !modern) dependencies.add("additionalRuntimeClasspath", coordinate)
    }
}

private fun Project.rosettaRepository() {
    val local = Properties()
    providers.fileContents(rootProject.layout.projectDirectory.file("rosetta-local.properties")).asText.orElse("").get().reader().use(local::load)
    fun option(key: String, fallback: String) = providers.gradleProperty(key).getOrElse(local.getProperty(key, fallback))
    val mode = option("rosetta.maven", "remote")
    val repo = when (mode) {
        "local" -> rootProject.file(option("rosetta.maven.path", "../../Rosetta_Library/build/maven-repository")).toURI()
        "remote" -> uri("https://raw.githubusercontent.com/Rasa-Novum/Rosetta_Library/maven/")
        else -> error("Unknown rosetta.maven mode '$mode'")
    }
    repositories.exclusiveContent {
        forRepository { repositories.maven(repo) { name = "${mode}Rosetta" } }
        filter { includeGroup("net.rasanovum.rosetta") }
    }
}
