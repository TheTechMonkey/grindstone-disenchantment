package com.techmonkey.grindstonedisenchantment;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class GrindstoneDisenchantment implements ModInitializer {
    public static final String MOD_ID = "grindstone_disenchantment";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ToolsConfig.load();
        PayloadTypeRegistry.serverboundPlay().register(ExtractRequestPayload.ID, ExtractRequestPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ExtractResultPayload.ID, ExtractResultPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ExtractRequestPayload.ID,
            (payload, context) -> ExtractionService.handle(context.player(), payload));
    }
}
