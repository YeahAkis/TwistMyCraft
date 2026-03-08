package org.notionsmp.twistmycraft.client;

import net.fabricmc.fabric.api.network.ClientSidePacketRegistry;
import org.notionsmp.twistmycraft.network.ModPackets;

import java.util.ArrayList;
import java.util.List;

public class ClientPackets {
    public static void init() {
        ClientSidePacketRegistry.INSTANCE.register(ModPackets.CHALLENGE_SYNC, (ctx, buf) -> {
            boolean running = buf.readBoolean();
            boolean paused = buf.readBoolean();
            int intervalTicks = buf.readInt();
            int intervalRemainingTicks = buf.readInt();
            int count = buf.readInt();
            List<ClientChallengeState.SyncEntry> entries = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                entries.add(new ClientChallengeState.SyncEntry(
                        buf.readLong(),
                        buf.readString(),
                        buf.readInt(),
                        buf.readInt()
                ));
            }
            ctx.getTaskQueue().execute(() -> ClientChallengeState.applySync(running, paused, intervalTicks, intervalRemainingTicks, entries));
        });

        ClientSidePacketRegistry.INSTANCE.register(ModPackets.CHAT_MESSAGE, (ctx, buf) -> {
            String name = buf.readString();
            String msg = buf.readString();
            int color = buf.readInt();
            boolean isMod = buf.readBoolean();
            ctx.getTaskQueue().execute(() -> ClientChatState.addMessage(name, msg, color, isMod));
        });
    }
}
