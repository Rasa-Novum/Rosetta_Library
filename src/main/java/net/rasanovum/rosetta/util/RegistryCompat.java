package net.rasanovum.rosetta.util;

//? if >=1.19.3 {
import net.minecraft.core.registries.Registries;
//?} else {
/*import net.minecraft.core.Registry;*/
//?}
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

/** Identifier and registry helpers. */
public final class RegistryCompat {
    private RegistryCompat() {}

    public static ResourceLocation getLocation(String location) {
        //? if <1.21 {
        /*return new ResourceLocation(location);
        *///?} else {
        return ResourceLocation.parse(location);
        //?}
    }

    public static ResourceLocation getLocation(String base, String path) {
        //? if <1.21 {
        /*return new ResourceLocation(base, path);
        *///?} else {
        return ResourceLocation.fromNamespaceAndPath(base, path);
        //?}
    }

    public static net.minecraft.world.level.block.state.BlockBehaviour.Properties blockProperties(
            ResourceLocation id,
            net.minecraft.world.level.block.state.BlockBehaviour.Properties properties
    ) {
        //? if >=26.1 {
        /*return properties.setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, id));
        *///?} else {
        return properties;
        //?}
    }

    public static net.minecraft.world.item.Item.Properties itemProperties(
            ResourceLocation id,
            net.minecraft.world.item.Item.Properties properties
    ) {
        //? if >=26.1 {
        /*return properties.setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, id));
        *///?} else {
        return properties;
        //?}
    }

    public static <T> T registryGet(net.minecraft.core.Registry<T> registry, ResourceLocation id) {
        //? if >=26.1 {
        /*return registry.getValue(id);
        *///?} else {
        return registry.get(id);
        //?}
    }

    public static ResourceKey<Level> dimensionKey(ResourceLocation id) {
        //? if >=1.19.3 {
        return ResourceKey.create(Registries.DIMENSION, id);
        //?} else {
        /*return ResourceKey.create(Registry.DIMENSION_REGISTRY, id);*/
        //?}
    }

    public static ResourceLocation keyLocation(ResourceKey<?> key) {
        //? if >=26.1 {
        /*return key.identifier();
        *///?} else {
        return key.location();
        //?}
    }
}
