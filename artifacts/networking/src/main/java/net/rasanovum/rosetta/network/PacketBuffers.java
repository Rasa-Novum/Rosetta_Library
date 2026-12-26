package net.rasanovum.rosetta.network;

import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.network.FriendlyByteBuf;

/** Temporary packet buffers. Callbacks borrow the buffer only for the duration of the call. */
public final class PacketBuffers {
    private PacketBuffers() {}

    public static <T> T withBuffer(int limit, Function<FriendlyByteBuf, T> action) {
        var buffer = new FriendlyByteBuf(Unpooled.buffer(Math.min(256, limit), limit));
        try {
            return action.apply(buffer);
        } catch (IndexOutOfBoundsException error) {
            throw new IllegalArgumentException("Encoded data exceeds " + limit + " bytes", error);
        } finally {
            buffer.release();
        }
    }

    public static int encodedSize(int limit, Consumer<FriendlyByteBuf> writer) {
        return withBuffer(limit, buffer -> {
            writer.accept(buffer);
            return buffer.writerIndex();
        });
    }

    public static byte[] encode(int limit, Consumer<FriendlyByteBuf> writer) {
        return withBuffer(limit, buffer -> {
            writer.accept(buffer);
            return ByteBufUtil.getBytes(buffer);
        });
    }

    public static <T> T decode(byte[] bytes, Function<FriendlyByteBuf, T> reader) {
        var buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(bytes));
        try {
            return reader.apply(buffer);
        } finally {
            buffer.release();
        }
    }
}
