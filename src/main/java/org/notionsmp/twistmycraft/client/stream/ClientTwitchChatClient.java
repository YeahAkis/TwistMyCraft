package org.notionsmp.twistmycraft.client.stream;

import net.minecraft.client.MinecraftClient;
import org.notionsmp.twistmycraft.client.ClientChatState;
import org.notionsmp.twistmycraft.stream.StreamSourceKey;
import org.notionsmp.twistmycraft.util.StoppableThread;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientTwitchChatClient extends StoppableThread {
    private final String channel;
    private final String sourceKey;
    private Socket socket;

    public ClientTwitchChatClient(String channel) {
        super("TwistMyCraft-Twitch-" + channel);
        this.channel = channel == null ? "" : channel.trim().toLowerCase();
        this.sourceKey = StreamSourceKey.twitchKey(this.channel);
    }

    @Override
    public void run() {
        if (channel.isBlank()) {
            return;
        }
        try (Socket s = new Socket("irc.chat.twitch.tv", 6667)) {
            socket = s;
            PrintWriter out = new PrintWriter(s.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));

            out.println("CAP REQ :twitch.tv/tags");
            out.println("PASS SCHMOOPIIE");
            out.println("NICK justinfan" + (int) (Math.random() * 100000));
            out.println("JOIN #" + channel);

            String line;
            while (isRunning() && (line = in.readLine()) != null) {
                if (line.startsWith("PING")) {
                    out.println("PONG :tmi.twitch.tv");
                    continue;
                }

                if (!line.contains("PRIVMSG")) {
                    continue;
                }

                String colorHex = "#FFFFFF";
                if (line.contains("color=")) {
                    int start = line.indexOf("color=") + 6;
                    int end = line.indexOf(";", start);
                    if (end != -1) {
                        String found = line.substring(start, end);
                        if (!found.isEmpty()) {
                            colorHex = found;
                        }
                    }
                }

                int color;
                try {
                    color = Integer.parseInt(colorHex.replace("#", ""), 16);
                } catch (Exception e) {
                    color = 0xFFFFFF;
                }

                boolean isMod = line.contains("mod=1") || line.contains("badges=broadcaster");

                String namePart = "display-name=";
                int nameStart = line.indexOf(namePart) + namePart.length();
                int nameEnd = line.indexOf(";", nameStart);
                if (nameStart < namePart.length() || nameEnd <= nameStart) {
                    continue;
                }
                String name = line.substring(nameStart, nameEnd);

                String[] parts = line.substring(line.indexOf("PRIVMSG")).split(" :", 2);
                if (parts.length < 2) {
                    continue;
                }
                String msg = parts[1];

                int msgColor = color;
                boolean mod = isMod;
                String displayName = name;
                String messageText = msg;
                MinecraftClient.getInstance().execute(() -> ClientChatState.addMessage(sourceKey, displayName, messageText, msgColor, mod));
            }
        } catch (Exception ignored) {
        } finally {
            socket = null;
        }
    }

    @Override
    protected void onShutdown() {
        Socket s = socket;
        if (s != null) {
            try {
                s.close();
            } catch (Exception ignored) {
            }
        }
    }
}
