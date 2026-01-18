package org.notionsmp.twistmycraft.stream;

import net.minecraft.server.MinecraftServer;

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

    public void run() {
        try {
            Socket socket = new Socket("irc.chat.twitch.tv", 6667);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            out.println("PASS SCHMOOPIIE");
            out.println("NICK justinfan" + (int)(Math.random() * 100000));
            out.println("JOIN #" + channel);

            String line;
            while ((line = in.readLine()) != null) {
                if (line.startsWith("PING")) {
                    out.println("PONG :tmi.twitch.tv");
                    continue;
                }

                int i = line.indexOf("PRIVMSG");
                if (i == -1) continue;

                String msg = line.substring(line.indexOf(":", 1) + 1).trim();
                handleMessage(msg);
            }
        } catch (Exception ignored) {}
    }
}
