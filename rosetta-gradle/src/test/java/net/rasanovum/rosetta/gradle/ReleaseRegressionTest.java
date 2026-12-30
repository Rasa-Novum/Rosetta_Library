package net.rasanovum.rosetta.gradle;

import static org.junit.jupiter.api.Assertions.*;
import static org.objectweb.asm.Opcodes.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Type;

class ReleaseRegressionTest {
    @TempDir Path dir;

    @Test
    void rejectsDevelopmentShadows() throws IOException {
        rejects("activeEffects", "activeEffects", "enableScissor", "create");
    }

    @Test
    void rejectsUnmappedNestedInjector() throws IOException {
        rejects("enableScissor", "f_1_", "m_2_", "create");
    }

    @Test
    void rejectsUnmappedInvocationOnAnotherClass() throws IOException {
        rejects("Tooltip;create", "f_1_", "enableScissor", "m_3_");
    }

    @Test
    void acceptsMappedHooksAndIgnoresSameNamedField() throws IOException {
        verify("f_1_", "enableScissor", "create");
    }

    private void rejects(String expected, String shadow, String method, String call) {
        var error = assertThrows(IllegalStateException.class, () -> verify(shadow, method, call));
        assertTrue(error.getMessage().contains("inner.jar!example/Hook") && error.getMessage().contains(expected), error::getMessage);
    }

    private void verify(String shadow, String method, String call) throws IOException {
        var mappings = Files.writeString(dir.resolve("names.tsrg"), """
                Game Game
                \tactiveEffects f_1_
                \tenableScissor f_4_
                \tenableScissor (IIII)V m_2_
                Tooltip Tooltip
                \tcreate (I)V m_3_
                """);
        var cls = new ClassWriter(0);
        cls.visit(V17, ACC_ABSTRACT, "example/Hook", null, "java/lang/Object", null);
        var target = cls.visitAnnotation("Lorg/spongepowered/asm/mixin/Mixin;", false);
        var owners = target.visitArray("value");
        owners.visit(null, Type.getObjectType("Game"));
        owners.visitEnd();
        target.visitEnd();
        cls.visitField(0, shadow, "I", null, null).visitAnnotation("Lorg/spongepowered/asm/mixin/Shadow;", true);
        var inject = cls.visitMethod(ACC_ABSTRACT, "hook", "()V", null, null)
                .visitAnnotation("Lorg/spongepowered/asm/mixin/injection/ModifyArg;", true);
        var methods = inject.visitArray("method");
        methods.visit(null, "enableScissor");
        methods.visitEnd();
        var at = inject.visitAnnotation("at", "Lorg/spongepowered/asm/mixin/injection/At;");
        at.visit("target", "LTooltip;create(I)V");
        at.visitEnd();
        inject.visitEnd();
        var inner = jar(Map.of(
                "META-INF/MANIFEST.MF", "Manifest-Version: 1.0\r\nMixinConfigs: example.mixins.json\r\n\r\n".getBytes(),
                "example.mixins.json", """
                        {"package":"example","client":["Hook"],"refmap":"example.refmap.json"}
                        """.getBytes(),
                "example.refmap.json", """
                        {"mappings":{"example/Hook":{"%s":"LGame;m_2_(IIII)V","LTooltip;%s(I)V":"LTooltip;m_3_(I)V"}}}
                        """.formatted(method, call).getBytes(),
                "example/Hook.class", cls.toByteArray()));
        var file = Files.write(dir.resolve("release.jar"), jar(Map.of("META-INF/jarjar/inner.jar", inner)));
        VerifyReleaseJarKt.verifyArchive(file.toFile(), mappings.toFile());
    }

    private byte[] jar(Map<String, byte[]> entries) throws IOException {
        var buffer = new ByteArrayOutputStream();
        try (var out = new JarOutputStream(buffer)) {
            for (var entry : entries.entrySet()) {
                out.putNextEntry(new JarEntry(entry.getKey()));
                out.write(entry.getValue());
                out.closeEntry();
            }
        }
        return buffer.toByteArray();
    }
}
