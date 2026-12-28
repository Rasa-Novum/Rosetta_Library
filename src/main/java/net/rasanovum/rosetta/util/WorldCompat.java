package net.rasanovum.rosetta.util;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

public final class WorldCompat {
    private WorldCompat() {}

    /** Returns null if the block has no step sound. */
    public static SoundEvent stepSound(LevelReader level, BlockState state) {
        //? if >=26.4 {
        /*return state.getSounds(level).stepSound().map(net.minecraft.core.Holder::value).orElse(null);
        *///?} else {
        return state.getSoundType().getStepSound();
        //?}
    }

    public static long chunkPosAsLong(int chunkX, int chunkZ) {
        //? if >=26.1 {
        /*return net.minecraft.world.level.ChunkPos.pack(chunkX, chunkZ);
        *///?} else {
        return net.minecraft.world.level.ChunkPos.asLong(chunkX, chunkZ);
        //?}
    }

    public static int chunkX(net.minecraft.world.level.ChunkPos pos) {
        //? if >=26.1 {
        /*return pos.x();
        *///?} else {
        return pos.x;
        //?}
    }

    public static int chunkZ(net.minecraft.world.level.ChunkPos pos) {
        //? if >=26.1 {
        /*return pos.z();
        *///?} else {
        return pos.z;
        //?}
    }

    public static long chunkPosToLong(net.minecraft.world.level.ChunkPos pos) {
        //? if >=26.1 {
        /*return pos.pack();
        *///?} else {
        return pos.toLong();
        //?}
    }

    public static int minBuildHeight(net.minecraft.world.level.LevelHeightAccessor level) {
        //? if >=26.1 {
        /*return level.getMinY();
        *///?} else {
        return level.getMinBuildHeight();
        //?}
    }

    public static net.minecraft.world.level.ChunkPos chunkPosFromBlockPos(net.minecraft.core.BlockPos pos) {
        //? if >=26.1 {
        /*return new net.minecraft.world.level.ChunkPos(pos.getX() >> 4, pos.getZ() >> 4);
        *///?} else {
        return new net.minecraft.world.level.ChunkPos(pos);
        //?}
    }

    public static int maxBuildHeight(net.minecraft.world.level.LevelHeightAccessor level) {
        //? if >=26.1 {
        /*return level.getMaxY() + 1;
        *///?} else {
        return level.getMaxBuildHeight();
        //?}
    }

    public static net.minecraft.world.level.chunk.LevelChunk getFullChunk(net.minecraft.world.level.Level level, int chunkX, int chunkZ) {
        //? if >=1.21 {
        var chunk = level.getChunkSource().getChunk(chunkX, chunkZ, net.minecraft.world.level.chunk.status.ChunkStatus.FULL, false);
        //?} else {
        /*var chunk = level.getChunkSource().getChunk(chunkX, chunkZ, net.minecraft.world.level.chunk.ChunkStatus.FULL, false);
        *///?}
        return chunk instanceof net.minecraft.world.level.chunk.LevelChunk levelChunk ? levelChunk : null;
    }
}
