package com.techmonkey.grindstonedisenchantment;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record ExtractResultPayload(int status, int extracted) implements CustomPayload {
    public static final int COMPLETE = 0;
    public static final int PARTIAL = 1;
    public static final int INVALID = 2;
    public static final int NO_BOOKS = 3;
    public static final int NO_SPACE = 4;
    public static final int NOT_FOUND = 5;
    public static final int NONE = 6;

    public static final Id<ExtractResultPayload> ID = new Id<>(
        Identifier.of(GrindstoneDisenchantment.MOD_ID, "result"));
    public static final PacketCodec<PacketByteBuf, ExtractResultPayload> CODEC = PacketCodec.tuple(
        PacketCodecs.VAR_INT, ExtractResultPayload::status,
        PacketCodecs.VAR_INT, ExtractResultPayload::extracted,
        ExtractResultPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
