package org.notionsmp.twistmycraft.stream;

import net.minecraft.server.MinecraftServer;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class TwitchChatClient extends ChatCommandHandler {
    private final String channel;
    private Socket socket;

    public TwitchChatClient(String channel, MinecraftServer server) {
        super(StreamSourceKey.twitchKey(channel), server);
        this.channel = channel.toLowerCase();
    }

    @Override
    public void run() {
        try {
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

                    if (line.contains("PRIVMSG")) {
                        String msg = line.substring(line.indexOf("PRIVMSG")).split(" :", 2)[1];
                        handleMessage(msg);
                    }
                }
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
