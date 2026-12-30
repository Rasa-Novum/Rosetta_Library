package net.rasanovum.rosetta.gradle

import dev.kikugie.stonecutter.controller.StonecutterControllerExtension
import dev.kikugie.stonecutter.build.StonecutterBuildExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property
import org.gradle.api.provider.SetProperty

private val legacyWidgetTypes = setOf("Button", "AbstractButton", "AbstractWidget", "Tooltip", "EditBox", "TextAndImageButton", "MultiLineTextWidget")

abstract class RosettaStonecutterExtension {
    abstract val profiles: SetProperty<String>
    abstract val modernClientAnnotation: Property<String>
    abstract val widgetTypes: SetProperty<String>
    abstract val widgetAdapters: MapProperty<String, String>
}

class RosettaStonecutterPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val options = project.extensions.create("rosettaStonecutter", RosettaStonecutterExtension::class.java)
        options.modernClientAnnotation.convention("// Client-only.")
        options.profiles.convention(setOf("common"))
        options.widgetTypes.convention(legacyWidgetTypes)
        options.widgetAdapters.convention(emptyMap())
        project.plugins.withId("dev.kikugie.stonecutter") {
            val controller = project.extensions.getByType(StonecutterControllerExtension::class.java)
            project.afterEvaluate {
                controller.parameters {
                    val selected = options.profiles.get()
                    require(selected.all { it in setOf("common", "legacyGui", "legacy1182", "legacy1192Registries", "widgets", "rendering", "renderingMethods", "clientAnnotations", "vanillaPackages", "guiMethods") }) {
                        "Unknown Rosetta Stonecutter profile: $selected"
                    }
                    if ("common" in selected) common()
                    if ("legacy1182" in selected && "common" !in selected) legacy1182()
                    if ("widgets" in selected) widgets(options)
                    if ("legacyGui" in selected && "common" !in selected) legacyGui()
                    if ("legacy1192Registries" in selected) legacy1192Registries()
                    if (eval(node.metadata.version, ">=26.3")) {
                        if ("renderingMethods" in selected) renderingMethods()
                        if ("rendering" in selected) rendering()
                    } else {
                        if ("rendering" in selected) rendering()
                        if ("renderingMethods" in selected) renderingMethods()
                    }
                    if ("clientAnnotations" in selected) clientAnnotations(options.modernClientAnnotation.get())
                    if ("vanillaPackages" in selected) vanillaPackages()
                    if ("guiMethods" in selected) guiMethods()
                }
            }
        }
    }
}

private fun StonecutterBuildExtension.rename(version: String, old: String, new: String) {
    replacements.string { direction.set(eval(node.metadata.version, ">=$version")); replace(old, new) }
}

private fun StonecutterBuildExtension.common() {
    rename("26.1", "onBlockStateChange(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;)V",
        "updatePOIOnBlockStateChange(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;)V")
    constants.match(node.metadata.project.substringAfterLast('-'), "fabric", "forge", "neoforge")
    legacyGui()
    legacy1182()
    val modern = eval(node.metadata.version, ">=26.1")
    constants.put("mc_26", modern)
    replacements.regex {
        direction.set(true)
        replace("""\s+extends\s+(?:net\.minecraft\.commands\.)?SharedSuggestionProvider\s*>(?=\s+void\s+registerCommands\s*\(\s*(?:com\.mojang\.brigadier\.)?CommandDispatcher\s*<)""",
            ">", "(?!)", "")
    }
    if (eval(node.metadata.version, ">=26.4")) {
        commandArguments()
        replacements.regex {
            direction.set(true)
            replace("""(?<![\w.])(?:net\.minecraft\.util\.)?Mth\.clamp(?=\s*\()""",
                "net.rasanovum.rosetta.util.MathCompat.clamp", "(?!)", "")
        }
        replacements.regex {
            direction.set(true)
            replace("""import\s+net\.minecraft\.commands\.SharedSuggestionProvider\s*;""", " ", "(?!)", "")
        }
    }
    rename("26.1", "ResourceLocation", "Identifier")
    replacements.regex {
        direction.set(modern)
        replace("\\bGuiGraphics\\b", "GuiGraphicsExtractor", "\\bGuiGraphicsExtractor\\b", "GuiGraphics")
    }
}

private fun StonecutterBuildExtension.commandArguments() {
    val methods = mapOf(
        "Bool" to "bool|getBool",
        "Integer" to "integer|getInteger",
        "Long" to "longArg|getLong",
        "Float" to "floatArg|getFloat",
        "Double" to "doubleArg|getDouble",
        "String" to "word|string|greedyString|getString"
    )
    methods.forEach { (type, names) ->
        val vanilla = if (type == "Bool") "Boolean" else type
        replacements.regex {
            direction.set(true)
            replace("""(?<![\w.])(?:com\.mojang\.brigadier\.arguments\.)?${type}ArgumentType(?=\.(?:$names)\s*[(;])""",
                "net.minecraft.commands.arguments.${vanilla}Argument", "(?!)", "")
        }
    }
}

private fun StonecutterBuildExtension.legacy1192Registries() {
    if (!eval(node.metadata.version, "<1.19.3")) return
    mapOf(
        "net.minecraft.core.registries.BuiltInRegistries" to "net.minecraft.core.Registry",
        "net.minecraft.core.registries.Registries" to "net.minecraft.core.Registry",
        "Registries.DIMENSION" to "Registry.DIMENSION_REGISTRY"
    ).forEach { (old, new) -> replacements.string { direction.set(true); replace(old, new) } }
    replacements.regex { direction.set(true); replace("\\bBuiltInRegistries\\b", "Registry", "\\bRegistry\\b", "BuiltInRegistries") }
    replacements.regex { direction.set(true); replace("\\bMapColor\\b", "MaterialColor", "\\bMaterialColor\\b", "MapColor") }
    replacements.string { direction.set(true); replace("org.joml.Vector4f", "com.mojang.math.Vector4f") }
}

private fun StonecutterBuildExtension.rendering() {
    rename("26.4", "net.minecraft.client.renderer.texture.DynamicTexture", "net.rasanovum.rosetta.client.render.DynamicTexture")
    if (eval(node.metadata.version, ">=26.4")) {
        replacements.regex {
            direction.set(true)
            replace("""\bAbstractTexture\b""", "TextureHandle", "(?!)", "")
        }
        // The view and sampler must share a receiver.
        replacements.regex {
            direction.set(true)
            replace("""\b(\w+)\.getTextureView\(\),\s*\1\.getSampler\(\)""",
                "$1.textureView(), $1.sampler()", "(?!)", "")
        }
    }
    val packages = linkedMapOf(
        "buffers.GpuBuffer" to "buffers.GpuBuffer",
        "buffers.GpuBufferSlice" to "buffers.GpuBufferSlice",
        "pipeline.RenderPipeline" to "pipeline.RenderPipeline",
        "pipeline.BindGroupLayout" to "pipeline.BindGroupLayout",
        "pipeline.BlendFunction" to "pipeline.BlendFunction",
        "pipeline.ColorTargetState" to "pipeline.ColorTargetState",
        "pipeline.DepthStencilState" to "pipeline.DepthStencilState",
        "shaders.UniformType" to "pipeline.UniformType",
        "platform.CompareOp" to "pipeline.CompareOp",
        "systems.CommandEncoder" to "commands.CommandEncoder",
        "systems.RenderPass" to "commands.RenderPass",
        "textures.GpuTextureView" to "textures.GpuTextureView",
        "textures.GpuSampler" to "textures.GpuSampler",
        "textures.AddressMode" to "textures.AddressMode",
        "textures.FilterMode" to "textures.FilterMode",
        "vertex.VertexFormat" to "vertex.VertexFormat",
        "PrimitiveTopology" to "pipeline.PrimitiveTopology",
        "GpuFormat" to "GpuFormat"
    )
    packages.forEach { (old, new) ->
        val renderPearl = eval(node.metadata.version, ">=26.3") &&
            (old !in setOf("pipeline.RenderPipeline", "vertex.VertexFormat") || eval(node.metadata.version, "<26.4"))
        replacements.string {
            direction.set(renderPearl)
            replace("com.mojang.blaze3d.$old", "com.mojang.renderpearl.api.$new")
        }
    }
}

private fun StonecutterBuildExtension.renderingMethods() {
    linkedMapOf(
        "VertexFormat.Mode" to "com.mojang.blaze3d.PrimitiveTopology",
        "VertexFormatElement.COLOR" to "DefaultVertexFormat.COLOR_SEMANTIC_NAME",
        ".getVertexFormat()" to ".getVertexFormatBinding(0)",
        ".getGameRenderState()" to ".gameRenderState()",
        ".getMainRenderTarget()" to ".gameRenderer.mainRenderTarget()",
        "GpuBuffer.MappedView" to "com.mojang.blaze3d.buffers.GpuBufferSlice.MappedView"
    ).forEach { (old, new) -> rename("26.2", old, new) }
}

private fun StonecutterBuildExtension.clientAnnotations(modern: String) {
    val loader = node.metadata.project.substringAfterLast('-')
    val annotations = mapOf(
        "fabric" to "@net.fabricmc.api.Environment(net.fabricmc.api.EnvType.CLIENT)",
        "forge" to "@net.minecraftforge.api.distmarker.OnlyIn(net.minecraftforge.api.distmarker.Dist.CLIENT)",
        "neoforge" to "@net.neoforged.api.distmarker.OnlyIn(net.neoforged.api.distmarker.Dist.CLIENT)",
        "neoforge-modern" to modern
    )
    val key = if (loader == "neoforge" && eval(node.metadata.version, ">=26.1")) "neoforge-modern" else loader
    val chosen = annotations.getValue(key)
    annotations.values.filter { it != chosen }.forEach { old ->
        replacements.string { direction.set(true); replace(old, chosen) }
    }
}

private fun StonecutterBuildExtension.widgets(options: RosettaStonecutterExtension) {
    if (!eval(node.metadata.version, "<1.20")) return
    val selectedTypes = options.widgetTypes.get()
    require(legacyWidgetTypes.containsAll(selectedTypes)) { "Unknown widget types: ${selectedTypes - legacyWidgetTypes}" }
    val adapters = selectedTypes.associate { type ->
        "net.minecraft.client.gui.components.$type" to "net.rasanovum.rosetta.client.gui.legacy.$type"
    } + options.widgetAdapters.get()
    adapters.forEach { (vanilla, legacy) ->
        replacements.regex {
            direction.set(true)
            val boundary = if (vanilla.endsWith(".")) "" else "\\b"
            replace("\\b${Regex.escape(vanilla)}$boundary", legacy, "\\b${Regex.escape(legacy)}$boundary", vanilla)
        }
    }
}

private fun StonecutterBuildExtension.legacyGui() {
    if (eval(node.metadata.version, "<1.20")) {
        replacements.string {
            direction.set(true)
            replace("net.minecraft.client.gui.GuiGraphicsExtractor", "com.mojang.blaze3d.vertex.PoseStack")
        }
        replacements.regex {
            direction.set(true)
            replace("\\bGuiGraphicsExtractor\\b", "PoseStack", "\\bPoseStack\\b", "GuiGraphicsExtractor")
        }
        replacements.string {
            direction.set(true)
            replace("net.minecraft.client.gui.GuiGraphics", "com.mojang.blaze3d.vertex.PoseStack")
        }
        replacements.regex {
            direction.set(true)
            replace("\\bGuiGraphics\\b", "PoseStack", "\\bPoseStack\\b", "GuiGraphics")
        }
        replacements.string { direction.set(true); replace("getGuiGraphics()", "getPoseStack()") }
    }
}

private fun StonecutterBuildExtension.legacy1182() {
    if (!eval(node.metadata.version, "<1.19")) return
    mapOf("literal" to "TextComponent", "translatable" to "TranslatableComponent").forEach { (factory, type) ->
        replacements.regex {
            direction.set(true)
            replace("\\b(?:net\\.minecraft\\.network\\.chat\\.)?Component\\.$factory\\(", "new net.minecraft.network.chat.$type(", "(?!)", "")
        }
    }
    replacements.regex {
        direction.set(true)
        replace("\\b(?:net\\.minecraft\\.network\\.chat\\.)?Component\\.empty\\(\\)", "new net.minecraft.network.chat.TextComponent(\"\")", "(?!)", "")
    }
    mapOf(
        "net.minecraftforge.event.level." to "net.minecraftforge.event.world.",
        "TickEvent.LevelTickEvent" to "TickEvent.WorldTickEvent",
        "ScreenEvent.Render." to "ScreenEvent.DrawScreenEvent.",
        "ConfigScreenHandler" to "ConfigGuiHandler",
        "ConfigScreenFactory" to "ConfigGuiFactory",
        "RenderGuiEvent" to "RenderGameOverlayEvent",
        "ClientPlayerNetworkEvent.LoggingIn" to "ClientPlayerNetworkEvent.LoggedInEvent",
        "ClientPlayerNetworkEvent.LoggingOut" to "ClientPlayerNetworkEvent.LoggedOutEvent"
    ).forEach { (modern, legacy) ->
        replacements.string { direction.set(true); replace(modern, legacy) }
    }
}

private fun StonecutterBuildExtension.vanillaPackages() {
    rename("1.21", "net.minecraft.world.level.chunk.ChunkStatus", "net.minecraft.world.level.chunk.status.ChunkStatus")
    rename("26.1", "net.minecraft.client.renderer.RenderType", "net.minecraft.client.renderer.rendertype.RenderType")
    rename("26.1", "import net.minecraft.Util;", "import net.minecraft.util.Util;")
}

private fun StonecutterBuildExtension.guiMethods() {
    val modern = eval(node.metadata.version, ">=26.1")
    mapOf("render" to "extractRenderState", "renderBackground" to "extractBackground").forEach { (old, new) ->
        replacements.regex {
            direction.set(modern)
            replace("\\bpublic void $old(?=\\(GuiGraphics(?:Extractor)? )", "public void $new",
                    "\\bpublic void $new(?=\\(GuiGraphics(?:Extractor)? )", "public void $old")
        }
    }
    mapOf(
        "super.render(guiGraphics," to "super.extractRenderState(guiGraphics,",
        "renderBackground(guiGraphics, mouseX, mouseY, partialTick)" to "extractBackground(guiGraphics, mouseX, mouseY, partialTick)",
        "renderBackground(guiGraphics, mouseX, mouseY, partialTicks)" to "extractBackground(guiGraphics, mouseX, mouseY, partialTicks)",
        "renderTransparentBackground(guiGraphics)" to "extractTransparentBackground(guiGraphics)",
        "renderBlurredBackground(partialTicks)" to "extractBlurredBackground(guiGraphics)"
    ).forEach { (old, new) -> rename("26.1", old, new) }
}
