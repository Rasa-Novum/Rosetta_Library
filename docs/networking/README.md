# Networking

[Install](../setup.md) `rosetta-networking` with core. The module also enables [permission sync](../core/README.md#permissions).

## Packet registration

Implement `RosettaPacket.write(FriendlyByteBuf)` and read fields in the same order with the same limits. Use a distinct class and ID per packet. In `ExamplePackets`, declare a shared channel and register both directions.

```java
static final RosettaNetwork.Channel CHANNEL = RosettaNetwork.channel("example_mod");

static void registerPackets() {
    CHANNEL.serverbound("rename", RenameC2S.class, RenameC2S::new, RenameC2S::handle);
    CHANNEL.clientbound("result", ResultS2C.class, ResultS2C::new);
}
```

Call `registerPackets()` during common initialization. Bind the handler during client initialization so a dedicated server never loads the client class.

```java
ExamplePackets.CHANNEL.clientHandler(ResultS2C.class, ClientPackets::handleResult);
```

`Channel.clientbound(id, type, reader)` looks up the handler by packet class at delivery. Packets without a handler are ignored. Register once with `Channel.clientHandler(type, handler)` or use the four-argument `clientbound` overload for a handler safe to load on both sides. Duplicate handlers throw.

| Direction | Send | Handler arguments |
| --- | --- | --- |
| To server | `RosettaNetwork.sendToServer(packet)` | Packet and `ServerPlayer` sender. Validate the request before changing state. |
| To client | `RosettaNetwork.sendToPlayer(packet, player)` | Packet and local `Player` |

## Paging and buffers

- `PacketPages.split(entries, headerBytes, maxCount, writer)` measures entries with your packet writer. Each page fits 512 KiB including the header and five bytes reserved for the VarInt count. A single oversized entry throws. Pages are ordered views of the input list. Empty input yields one empty page.
- `PacketBuffers.encodedSize(limit, writer)` measures bytes. `encode(limit, writer)` returns a byte array and `decode(bytes, reader)` reads it. Use `withBuffer(limit, action)` for scratch space. Buffers expire when the callback returns.

## Snapshot requests

Create one `SyncRequests<T>(combine, send)` per snapshot service. Call `request(value, player)` on the server thread. The first request sends immediately. Requests during the next 100 ticks merge into one pending send per player. Leaving, changing dimension or stopping the server clears pending work.
