package net.rasanovum.rosetta.mixin.client;

//? if >=26.1 {
/*import net.minecraft.client.player.ClientInput;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientInput.class)
public interface ClientInputAccessor {
    @Accessor("moveVector") void rosetta$setMoveVector(Vec2 vector);
}
*///?}
