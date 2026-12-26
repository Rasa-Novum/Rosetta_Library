package net.rasanovum.rosetta.registry;

import net.minecraft.resources.ResourceLocation;

import java.util.function.Supplier;

public interface RegistryHandle<T> extends Supplier<T> {
    ResourceLocation id();
}
