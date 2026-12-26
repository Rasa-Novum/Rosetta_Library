package net.rasanovum.rosetta.network;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.network.FriendlyByteBuf;

/** Pages an ordered, VarInt-counted list using the same entry encoder as the packet. */
public final class PacketPages {
    public static final int MAX_BYTES = 512 * 1024;

    public static <T> List<List<T>> split(List<T> entries, int headerBytes, int maxCount,
                                          BiConsumer<FriendlyByteBuf, T> writer) {
        if (maxCount < 1 || headerBytes < 0 || headerBytes >= MAX_BYTES - 5) {
            throw new IllegalArgumentException("Invalid packet header size or page count limit");
        }
        int available = MAX_BYTES - headerBytes - 5;
        return PacketBuffers.withBuffer(available, scratch -> {
            List<List<T>> pages = new ArrayList<>();
            int start = 0;
            int used = 0;
            for (int i = 0; i < entries.size(); i++) {
                scratch.clear();
                writer.accept(scratch, entries.get(i));
                if (i - start == maxCount || used + scratch.writerIndex() > available) {
                    pages.add(entries.subList(start, i));
                    start = i;
                    used = 0;
                }
                used += scratch.writerIndex();
            }
            pages.add(entries.subList(start, entries.size()));
            return pages;
        });
    }

    private PacketPages() {}
}
