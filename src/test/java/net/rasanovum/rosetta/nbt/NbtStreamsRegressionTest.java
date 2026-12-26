package net.rasanovum.rosetta.nbt;

import io.netty.buffer.Unpooled;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NbtStreamsRegressionTest {
    @Test
    void namedAndNamelessCompoundsUseTheSameReader() {
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            var tag = new CompoundTag();
            for (int i = 0; i < 2; i++) {
                buffer.clear();
                buffer.writeByte(42);
                NbtStreams.writeCompound(buffer, tag);
                buffer.writeByte(7);
                assertEquals(10, buffer.getUnsignedByte(1));
                assertEquals(0, buffer.getShort(2));
                buffer.readerIndex(1);
                assertEquals(tag, NbtStreams.readCompound(buffer, 1024, false));
                assertEquals(7, buffer.readByte());
                buffer.setIndex(3, buffer.writerIndex() - 1);
                buffer.setByte(3, 10);
                assertThrows(IllegalArgumentException.class, () -> NbtStreams.readCompound(buffer, 1024, false));
                assertEquals(tag, NbtStreams.readCompound(buffer, 1024, true));
                assertFalse(buffer.isReadable());
                tag.putInt("answer", 42);
            }
        } finally {
            buffer.release();
        }
    }

    @Test
    void rejectsOversizedOrInvalidRecords() {
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            var tag = new CompoundTag();
            tag.putByteArray("payload", new byte[2048]);
            NbtStreams.writeCompound(buffer, tag);
            assertThrows(RuntimeException.class, () -> NbtStreams.readCompound(buffer, 128, false));
            buffer.readerIndex(0);
            buffer.setByte(2, 1);
            assertThrows(IllegalArgumentException.class, () -> NbtStreams.readCompound(buffer, 4096, true));
        } finally {
            buffer.release();
        }
    }
}
