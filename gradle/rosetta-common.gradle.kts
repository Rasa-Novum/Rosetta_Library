import java.util.Properties
import org.gradle.api.plugins.BasePluginExtension
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.testing.Test
import org.gradle.api.tasks.bundling.AbstractArchiveTask
import org.gradle.language.jvm.tasks.ProcessResources

val module = if (project.parent == rootProject) "core" else project.parent!!.name
val properties = Properties().apply {
    rootProject.file("gradle.properties").inputStream().use(::load)
    rootProject.file("versions/${project.name}/gradle.properties").inputStream().use(::load)
    if (module != "core") {
        project.parent!!.file("gradle.properties").inputStream().use(::load)
        file("gradle.properties").takeIf { it.isFile }?.inputStream()?.use(::load)
    }
}
properties.forEach { key, value -> extra[key.toString()] = value }
fun prop(key: String): String = properties.getProperty(key) ?: error("Missing property '$key' in $path")
val loader = project.name.substringAfterLast('-')
val legacyFabric = loader == "fabric" && !prop("deps.minecraft").startsWith("26.")
val targetJava = prop("java_version").toInt()
version = prop(when (module) { "core" -> "mod_version"; "config" -> "config_version"; else -> "module_version" })
configure<BasePluginExtension> { archivesName = prop("archives_base_name") }
configure<JavaPluginExtension> {
    toolchain.languageVersion = JavaLanguageVersion.of(targetJava)
    withSourcesJar()
}
tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(targetJava)
}
tasks.named<AbstractArchiveTask>(if (legacyFabric) "remapJar" else "jar") {
    archiveClassifier.set(project.name)
}
tasks.named<AbstractArchiveTask>(if (legacyFabric) "remapSourcesJar" else "sourcesJar") {
    archiveClassifier.set("${project.name}-sources")
}
if (loader != "fabric" && module in setOf("core", "config")) {
    tasks.named<Jar>("jar") { exclude("net/rasanovum/rosetta/loaders/fabric/mixin/**") }
}
tasks.named<ProcessResources>("processResources") {
    if (loader != "forge" || prop("deps.minecraft") != "1.18.2") exclude("rosetta-legacy.mixins.json")
    val drop = prop("deps.minecraft").takeIf { it.startsWith("26.") }?.substringAfter('.')?.substringBefore('.')?.toInt() ?: 0
    filesMatching("rosetta-common.mixins.json") {
        filter { line: String ->
            when {
                (line.contains("CommandBoxMixin") || line.contains("ParseContextMixin")) && drop < 4 -> null
                else -> line
            }
        }
    }
    inputs.property("legacyResourceHooks", prop("deps.minecraft") == "1.18.2")
    if (prop("deps.minecraft") == "1.18.2") {
        filesMatching(listOf("runeweaver.mixins.json", "runeweaver.forge.mixins.json")) {
            filter { line: String ->
                when {
                    line.contains("ResourceManagerImplMixinArray") -> null
                    line.contains("NamespaceResourceManagerMixin") -> line.replace("\",", "\"")
                    else -> line
                }
            }
        }
    }
    val legacyCreativeTabs = prop("deps.minecraft") in setOf("1.18.2", "1.19.2")
    val legacyBlendMode = prop("deps.minecraft") in setOf("1.18.2", "1.19.2", "1.20.1")
    filesMatching("rosetta-client.mixins.json") {
        filter { line: String ->
            when {
                line.contains("BlendModeAccessor") && !legacyBlendMode -> null
                line.contains("LegacyClientShutdownMixin") && (loader != "forge" || prop("deps.minecraft") != "1.18.2") -> null
                line.contains("LegacyCreative") && !legacyCreativeTabs -> null
                line.contains("CreativeModeTabsAccessor") && legacyCreativeTabs -> null
                line.contains("PictureInPictureRendererAccessor") && drop < 3 -> null
                line.contains("ClientInputAccessor") && drop == 0 -> null
                line.contains("AbstractTextureSamplerAccessor") && drop !in 1..3 -> null
                line.contains("TextureResourcesMixin") && drop < 4 -> null
                else -> line
            }
        }
    }
    if (module == "config" && loader != "neoforge") {
        filesMatching("rosetta-config.mixins.json") {
            filter { line: String -> line.takeUnless { it.contains("ConfigButtonMixin") } }
        }
    }
    val props = mutableMapOf<String, Any>(
        "version" to project.version,
        "module_version" to prop("module_version"),
        "rosetta_version" to prop("mod_version"),
        "icon_property" to (if (drop >= 2) "iconFile" else "logoFile"),
        "mixin_compatibility" to "JAVA_$targetJava",
        "mod_name" to prop("mod_name"),
        "mod_description" to prop("mod_description"),
        "mod_license" to prop("mod_license"),
        "mod_homepage" to prop("mod_homepage"),
        "mod_sources" to prop("mod_sources"),
        "mod_issues" to prop("mod_issues"),
        "mod_authors" to prop("mod_authors"),
    )
    if (module == "config") props["midnight_version"] = prop("deps.midnightlib").substringBefore('+')
    if (loader == "fabric") {
        // Loom reads the JSON templates before Gradle expands their quoted placeholders.
        fun escape(value: String) = groovy.json.JsonOutput.toJson(value).removeSurrounding("\"")
        props["mod_description"] = escape(prop("mod_description"))
        props["mod_authors"] = prop("mod_authors").split(",").joinToString("\",\"") { escape(it.trim()) }
        props["minecraft_version"] = properties.getProperty("deps.minecraft_range") ?: prop("deps.minecraft")
        props["loader_version"] = prop("deps.loader")
    } else {
        props["minecraft_version_range"] = prop("deps.minecraft_range")
        props["loader_version_range"] = if (loader == "forge") prop("deps.forge_range") else "[4,)"
    }
    inputs.properties(props)
    filesMatching(listOf("fabric.mod.json", "META-INF/mods.toml", "META-INF/neoforge.mods.toml",
        "runeweaver.mixins.json", "runeweaver.forge.mixins.json", "rosetta-client.mixins.json",
        "rosetta-attachments.forge.mixins.json", "rosetta-common.mixins.json")) { expand(props) }
    if (loader != "forge") exclude("rosetta-attachments.forge.mixins.json")
    exclude(if (loader == "forge") "runeweaver.mixins.json" else "runeweaver.forge.mixins.json")
    if (loader != "fabric") exclude("fabric.mod.json")
    if (loader != "forge") exclude("META-INF/mods.toml")
    if (loader != "neoforge") exclude("META-INF/neoforge.mods.toml")
    if (loader != "fabric" && module in setOf("core", "config")) exclude("rosetta.mixins.json")
}

dependencies {
    // Legacy Loom's namedElements omits core's nested permissions API in loader-backed tests.
    if (legacyFabric && module in setOf("config", "resources", "resources-sync")) {
        add("testRuntimeOnly", "me.lucko:fabric-permissions-api:${prop("deps.fabric-permissions-api")}")
    }
    if (loader == "forge" && module in setOf("core", "config")) { // Fabric Loader and NeoForge provide MixinExtras at runtime.
        val mixinExtrasVersion = rootProject.property("deps.mixinextras")
        add("compileOnly", "io.github.llamalad7:mixinextras-common:$mixinExtrasVersion")
        if (module == "core") add("annotationProcessor", "io.github.llamalad7:mixinextras-common:$mixinExtrasVersion")
        add("jarJar", "io.github.llamalad7:mixinextras-forge:$mixinExtrasVersion")
    }
}

repositories { mavenCentral() }
val resourcesModule = module == "resources" || module == "resources-sync"
if (resourcesModule) tasks.named<Jar>("jar") { from(project.parent!!.file("LICENSE.txt")) }
if (module != "attachments") {
    dependencies {
        if (resourcesModule && loader == "fabric") {
            add("testImplementation", "net.fabricmc:fabric-loader-junit:${prop("deps.loader")}")
        } else {
            add("testImplementation", platform("org.junit:junit-bom:5.10.2"))
            add("testImplementation", "org.junit.jupiter:junit-jupiter")
            add("testRuntimeOnly", "org.junit.platform:junit-platform-launcher")
        }
    }
    tasks.named<Test>("test") { useJUnitPlatform() }
    configure<SourceSetContainer> {
        val main = getByName("main")
        named("test") {
            compileClasspath += main.compileClasspath + main.output
            runtimeClasspath += main.runtimeClasspath + main.output
        }
    }
}

if (module == "core" && loader == "fabric") {
    val permissions = "me.lucko:fabric-permissions-api:${prop("deps.fabric-permissions-api")}"
    dependencies.add(if (legacyFabric) "modImplementation" else "implementation", permissions)
    dependencies.add("include", permissions)
    if (!legacyFabric) dependencies.add("testRuntimeOnly", "net.fabricmc:fabric-loader-junit:${prop("deps.loader")}")
}
if (module == "config" && project.name == "1.20.1-fabric") {
    dependencies.add("testImplementation", "net.fabricmc:fabric-loader-junit:${prop("deps.loader")}")
    tasks.named<Test>("test") { systemProperty("fabric.debug.disableModIds", "rosetta_networking") }
}
