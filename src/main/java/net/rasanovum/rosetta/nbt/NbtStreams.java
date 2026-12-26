package net.rasanovum.rosetta.nbt;

import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.ByteBufOutputStream;
import java.io.ByteArrayInputStream;
import java.io.DataInput;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.SequenceInputStream;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;

public final class NbtStreams {
    private static final byte[] ROOT = {Tag.TAG_COMPOUND, 0, 0};

    private NbtStreams() {}

    /** Disk NBT keeps the empty root name even when packet NBT omits it. */
    public static void writeCompound(FriendlyByteBuf buffer, CompoundTag tag) {
        try {
            NbtIo.write(tag, new ByteBufOutputStream(buffer));
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    /** Isolate each legacy record so an empty nameless compound cannot consume the next record. */
    public static CompoundTag readCompound(FriendlyByteBuf buffer, long maxBytes, boolean allowLegacy) {
        int start = buffer.readerIndex();
        int length = buffer.readableBytes();
        if (maxBytes < 2 || length < 2 || buffer.getByte(start) != Tag.TAG_COMPOUND) {
            throw new IllegalArgumentException("Invalid compound root or byte limit");
        }
        int limit = (int) Math.min(length, maxBytes);
        if (length >= 3 && buffer.getShort(start + 1) == 0) {
            return readCompound(new ByteBufInputStream(buffer, limit), maxBytes);
        }
        if (!allowLegacy || (length > 2 && buffer.getByte(start + 1) == 0)) {
            throw new IllegalArgumentException("Expected empty NBT root name");
        }
        // Prepend the missing name without copying the payload.
        buffer.skipBytes(1);
        return readCompound(new DataInputStream(new SequenceInputStream(
                new ByteArrayInputStream(ROOT), new ByteBufInputStream(buffer, limit - 1))), maxBytes);
    }

    public static CompoundTag readCompound(DataInput input, long maxBytes) {
        try {
            //? if >1.20.1 {
            return NbtIo.read(input, NbtAccounter.create(maxBytes));
            //?} else {
            /*return NbtIo.read(input, new NbtAccounter(maxBytes));
            *///?}
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    /** Before 1.20.2 neither visitor overload enforces maxBytes. Bound the input separately. */
    public static void parseCompressed(Path path, StreamTagVisitor visitor, long maxBytes) throws IOException {
        //? if >=1.20.2 {
        NbtIo.parseCompressed(path, visitor, NbtAccounter.create(maxBytes));
        //?} else {
        /*NbtIo.parseCompressed(path.toFile(), visitor);
        *///?}
    }

    public static void parse(DataInput input, StreamTagVisitor visitor, long maxBytes) throws IOException {
        //? if >1.20.1 {
        NbtIo.parse(input, visitor, NbtAccounter.create(maxBytes));
        //?} else {
        /*NbtIo.parse(input, visitor);
        *///?}
    }
}
