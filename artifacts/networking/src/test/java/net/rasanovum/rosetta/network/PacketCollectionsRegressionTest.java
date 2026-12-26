package net.rasanovum.rosetta.network;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PacketCollectionsRegressionTest {
    @Test
    void splitsAtByteAndCountBoundariesAndRejectsOneOversizedEntry() {
        int header = PacketPages.MAX_BYTES - 5 - 4;
        assertEquals(List.of(List.of(1, 2), List.of(3), List.of(4)),
                PacketPages.split(List.of(1, 2, 3, 4), header, 2, FriendlyByteBuf::writeZero));
        var error = assertThrows(IllegalArgumentException.class,
                () -> PacketPages.split(List.of(5), header, 2, FriendlyByteBuf::writeZero));
        assertTrue(error.getMessage().contains("4 bytes"));
        assertThrows(IllegalArgumentException.class, () -> PacketPages.split(List.of(1), header, 0, FriendlyByteBuf::writeZero));
    }

    @Test
    void boundsTemporaryBuffersAndReleasesThemOnFailure() {
        var bytes = PacketBuffers.encode(4, buf -> buf.writeInt(42));
        assertEquals(4, PacketBuffers.encodedSize(4, buf -> buf.writeInt(42)));
        assertEquals(42, PacketBuffers.decode(bytes, FriendlyByteBuf::readInt).intValue());
        var borrowed = new FriendlyByteBuf[1];
        assertThrows(IllegalArgumentException.class, () -> PacketBuffers.encode(3, buf -> {
            borrowed[0] = buf;
            buf.writeInt(42);
        }));
        assertEquals(0, borrowed[0].refCnt());
        assertThrows(IllegalStateException.class, () -> PacketBuffers.decode(bytes, buf -> {
            borrowed[0] = buf;
            throw new IllegalStateException();
        }));
        assertEquals(0, borrowed[0].refCnt());
    }

    @Test
    void rejectsInvalidLengthsBeforeReadingElements() {
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            for (int invalid : new int[] {-1, 4}) {
                buffer.clear();
                buffer.writeVarInt(invalid);
                assertThrows(IllegalArgumentException.class, () -> PacketCollections.read(buffer, 3, b -> fail("read element")));
            }
            buffer.clear();
            buffer.writeVarInt(65_537);
            assertThrows(IllegalArgumentException.class, () -> PacketCollections.read(buffer, FriendlyByteBuf::readVarInt));
            buffer.clear();
            PacketCollections.write(buffer, List.of(1, 2, 3), FriendlyByteBuf::writeVarInt);
            assertEquals(List.of(1, 2, 3), PacketCollections.read(buffer, 3, FriendlyByteBuf::readVarInt));
        } finally {
            buffer.release();
        }
    }
}
