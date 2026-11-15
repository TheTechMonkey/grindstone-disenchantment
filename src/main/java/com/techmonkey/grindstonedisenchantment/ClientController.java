package com.techmonkey.grindstonedisenchantment;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.screen.ingame.GrindstoneScreen;
import net.minecraft.text.Text;

public final class ClientController {
    private static Text status;
    private static long statusUntil;

    private ClientController() {
    }

    public static void split(GrindstoneScreen screen) {
        send(screen.getScreenHandler().syncId, ExtractRequestPayload.MODE_SPLIT, "");
    }

    public static void all(GrindstoneScreen screen) {
        send(screen.getScreenHandler().syncId, ExtractRequestPayload.MODE_ALL, "");
    }

    public static void extract(int syncId, String enchantmentId) {
        send(syncId, ExtractRequestPayload.MODE_PICK, enchantmentId);
    }

    private static void send(int syncId, int mode, String enchantmentId) {
        if (!ClientPlayNetworking.canSend(ExtractRequestPayload.ID)) {
            show(Text.translatable("grindstone_disenchantment.message.server_required"));
            return;
        }
        ClientPlayNetworking.send(new ExtractRequestPayload(syncId, mode, enchantmentId));
        show(Text.translatable("grindstone_disenchantment.message.working"));
    }

    public static void handleResult(ExtractResultPayload result) {
        String key = switch (result.status()) {
            case ExtractResultPayload.COMPLETE -> "grindstone_disenchantment.message.complete";
            case ExtractResultPayload.PARTIAL -> "grindstone_disenchantment.message.partial";
            case ExtractResultPayload.NO_BOOKS -> "grindstone_disenchantment.message.books";
            case ExtractResultPayload.NO_SPACE -> "grindstone_disenchantment.message.space";
            case ExtractResultPayload.NOT_FOUND -> "grindstone_disenchantment.message.not_found";
            case ExtractResultPayload.NONE -> "grindstone_disenchantment.message.none";
            default -> "grindstone_disenchantment.message.invalid";
        };
        show(Text.translatable(key, result.extracted()));
    }

    public static Text status() {
        return status != null && System.currentTimeMillis() < statusUntil ? status : null;
    }

    private static void show(Text message) {
        status = message;
        statusUntil = System.currentTimeMillis() + 5000L;
    }
}
