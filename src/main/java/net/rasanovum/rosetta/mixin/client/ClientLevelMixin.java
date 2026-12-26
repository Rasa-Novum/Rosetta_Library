package net.rasanovum.rosetta.mixin.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.rasanovum.rosetta.event.ClientHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
    @Inject(method = "unload", at = @At("HEAD"))
    private void rosetta$chunkUnloaded(LevelChunk chunk, CallbackInfo ci) {
        ClientHooks.chunkUnloaded(chunk);
    }
}
