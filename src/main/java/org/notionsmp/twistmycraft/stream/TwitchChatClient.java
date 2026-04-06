package org.notionsmp.twistmycraft.stream;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import org.notionsmp.twistmycraft.network.payload.ChatMessagePayload;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class TwitchChatClient extends ChatCommandHandler {
    private final String channel;

    public TwitchChatClient(String channel, MinecraftServer server) {
        super(server);
        this.channel = channel.toLowerCase();
    }

    @Override
    public void run() {
        try {
            Socket socket = new Socket("irc.chat.twitch.tv", 6667);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            out.println("CAP REQ :twitch.tv/tags");
            out.println("PASS SCHMOOPIIE");
            out.println("NICK justinfan" + (int) (Math.random() * 100000));
            out.println("JOIN #" + channel);

            String line;
            while ((line = in.readLine()) != null) {
                if (line.startsWith("PING")) {
                    out.println("PONG :tmi.twitch.tv");
                    continue;
                }

                if (line.contains("PRIVMSG")) {
                    String colorHex = "#FFFFFF";
                    if (line.contains("color=")) {
                        int start = line.indexOf("color=") + 6;
                        int end = line.indexOf(";", start);
                        if (end != -1) {
                            String found = line.substring(start, end);
                            if (!found.isEmpty()) colorHex = found;
                        }
                    }

                    int color = Integer.parseInt(colorHex.replace("#", ""), 16);
                    boolean isMod = line.contains("mod=1") || line.contains("badges=broadcaster");

                    String namePart = "display-name=";
                    int nameStart = line.indexOf(namePart) + namePart.length();
                    int nameEnd = line.indexOf(";", nameStart);
                    String name = line.substring(nameStart, nameEnd);

                    String msg = line.substring(line.indexOf("PRIVMSG")).split(" :", 2)[1];

                    broadcastToClient(name, msg, color, isMod);
                    handleMessage(msg);
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void broadcastToClient(String name, String msg, int color, boolean isMod) {
        server.execute(() -> {
            ChatMessagePayload payload = new ChatMessagePayload(name, msg, color, isMod);
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                ServerPlayNetworking.send(p, payload);
            }
        });
    }
}
