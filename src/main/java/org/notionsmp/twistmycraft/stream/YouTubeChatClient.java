package org.notionsmp.twistmycraft.stream;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.network.ServerSidePacketRegistry;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import org.notionsmp.twistmycraft.network.ModPackets;

import java.io.InputStreamReader;
import java.net.URL;
import java.util.HashSet;
import java.util.Set;

public class YouTubeChatClient extends ChatCommandHandler {
    private final String videoId;
    private final String apiKey;
    private final Set<String> seen = new HashSet<>();
    private String liveChatId;

    public YouTubeChatClient(String videoId, MinecraftServer server, String apiKey) {
        super(server);
        this.videoId = videoId;
        this.apiKey = apiKey;
    }

    @Override
    public void run() {
        try {
            resolveLiveChatId();
            while (true) {
                poll();
                Thread.sleep(3000);
            }
        } catch (Exception ignored) {
        }
    }

    private void resolveLiveChatId() throws Exception {
        URL url = new URL(
                "https://www.googleapis.com/youtube/v3/videos?part=liveStreamingDetails&id="
                        + videoId + "&key=" + apiKey
        );

        JsonObject root = new JsonParser()
                .parse(new InputStreamReader(url.openStream()))
                .getAsJsonObject();

        liveChatId = root.getAsJsonArray("items")
                .get(0).getAsJsonObject()
                .getAsJsonObject("liveStreamingDetails")
                .get("activeLiveChatId").getAsString();
    }

    private void poll() throws Exception {
        URL url = new URL(
                "https://www.googleapis.com/youtube/v3/liveChat/messages?liveChatId="
                        + liveChatId + "&part=snippet,authorDetails&key=" + apiKey
        );

        JsonObject root = new JsonParser()
                .parse(new InputStreamReader(url.openStream()))
                .getAsJsonObject();

        JsonArray items = root.getAsJsonArray("items");

        for (int i = 0; i < items.size(); i++) {
            JsonObject obj = items.get(i).getAsJsonObject();
            String id = obj.get("id").getAsString();
            if (!seen.add(id)) continue;

            JsonObject snippet = obj.getAsJsonObject("snippet");
            JsonObject author = obj.getAsJsonObject("authorDetails");

            String msg = snippet.get("displayMessage").getAsString();
            String name = author.get("displayName").getAsString();
            boolean isMod = author.get("isChatModerator").getAsBoolean() || author.get("isChatOwner").getAsBoolean();

            int color = isMod ? 0x5555FF : 0xAAAAAA;

            broadcastToClient(name, msg, color, isMod);
            handleMessage(msg);
        }
    }

    private void broadcastToClient(String name, String msg, int color, boolean isMod) {
        server.execute(() -> {
            PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
            buf.writeString(name);
            buf.writeString(msg);
            buf.writeInt(color);
            buf.writeBoolean(isMod);
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                ServerSidePacketRegistry.INSTANCE.sendToPlayer(p, ModPackets.CHAT_MESSAGE, buf);
            }
        });
    }
}