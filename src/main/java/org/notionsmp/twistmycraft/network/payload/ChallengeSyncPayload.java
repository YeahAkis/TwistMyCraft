package org.notionsmp.twistmycraft.network.payload;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public record ChallengeSyncPayload(
        boolean running,
        boolean paused,
        int intervalTicks,
        int intervalRemainingTicks,
        List<Entry> entries
) implements CustomPayload {
    public static final Id<ChallengeSyncPayload> ID = new Id<>(Identifier.of("twistmycraft", "challenge_sync"));

    public static final PacketCodec<PacketByteBuf, ChallengeSyncPayload> CODEC = PacketCodec.ofStatic(
            (buf, payload) -> {
                buf.writeBoolean(payload.running);
                buf.writeBoolean(payload.paused);
                buf.writeVarInt(payload.intervalTicks);
                buf.writeVarInt(payload.intervalRemainingTicks);
                buf.writeVarInt(payload.entries.size());
                for (Entry entry : payload.entries) {
                    buf.writeVarLong(entry.token);
                    buf.writeString(entry.id);
                    buf.writeVarInt(entry.totalTicks);
                    buf.writeVarInt(entry.remainingTicks);
                }
            },
            buf -> {
                boolean running = buf.readBoolean();
                boolean paused = buf.readBoolean();
                int intervalTicks = buf.readVarInt();
                int intervalRemainingTicks = buf.readVarInt();
                int count = buf.readVarInt();
                List<Entry> entries = new ArrayList<>(Math.max(0, count));
                for (int i = 0; i < count; i++) {
                    entries.add(new Entry(
                            buf.readVarLong(),
                            buf.readString(),
                            buf.readVarInt(),
                            buf.readVarInt()
                    ));
                }
                return new ChallengeSyncPayload(running, paused, intervalTicks, intervalRemainingTicks, entries);
            }
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }

    public record Entry(long token, String id, int totalTicks, int remainingTicks) {
    }
}

