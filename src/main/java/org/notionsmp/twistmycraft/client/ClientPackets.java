package org.notionsmp.twistmycraft.client;

import net.fabricmc.fabric.api.network.ClientSidePacketRegistry;
import org.notionsmp.twistmycraft.challenge.ChallengeType;
import org.notionsmp.twistmycraft.network.ModPackets;

public class ClientPackets {
    public static void init() {
        ClientSidePacketRegistry.INSTANCE.register(ModPackets.START, (ctx, buf) -> {
            ChallengeType type = buf.readEnumConstant(ChallengeType.class);
            ctx.getTaskQueue().execute(() -> ClientChallengeState.start(type));
        });

        ClientSidePacketRegistry.INSTANCE.register(ModPackets.END, (ctx, buf) -> {
            ctx.getTaskQueue().execute(ClientChallengeState::end);
        });

        ClientSidePacketRegistry.INSTANCE.register(ModPackets.BAR, (ctx, buf) -> {
            int t = buf.readInt();
            int m = buf.readInt();
            ctx.getTaskQueue().execute(() -> {
                ClientChallengeState.barTicks = t;
                ClientChallengeState.barMax = m;
            });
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