package org.notionsmp.twistmycraft.network.payload;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record ChatMessagePayload(String name, String message, int color, boolean isMod) implements CustomPayload {
    public static final Id<ChatMessagePayload> ID = new Id<>(Identifier.of("twistmycraft", "chat_message"));

    public static final PacketCodec<PacketByteBuf, ChatMessagePayload> CODEC = PacketCodec.ofStatic(
            (buf, payload) -> {
                buf.writeString(payload.name);
                buf.writeString(payload.message);
                buf.writeInt(payload.color);
                buf.writeBoolean(payload.isMod);
            },
            buf -> new ChatMessagePayload(
                    buf.readString(),
                    buf.readString(),
                    buf.readInt(),
                    buf.readBoolean()
            )
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}

