package com.techmonkey.grindstonedisenchantment;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record ExtractRequestPayload(int syncId, int mode, String enchantmentId) implements CustomPayload {
    public static final int MODE_SPLIT = 0;
    public static final int MODE_PICK = 1;
    public static final int MODE_ALL = 2;

    public static final Id<ExtractRequestPayload> ID = new Id<>(
        Identifier.of(GrindstoneDisenchantment.MOD_ID, "extract"));
    public static final PacketCodec<PacketByteBuf, ExtractRequestPayload> CODEC = PacketCodec.tuple(
        PacketCodecs.VAR_INT, ExtractRequestPayload::syncId,
        PacketCodecs.VAR_INT, ExtractRequestPayload::mode,
        PacketCodecs.STRING, ExtractRequestPayload::enchantmentId,
        ExtractRequestPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
