package com.techmonkey.grindstonedisenchantment;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.screen.ingame.GrindstoneScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public final class GrindstoneDisenchantmentClient implements ClientModInitializer {
    private static final int GRINDSTONE_WIDTH = 176;
    private static final int GRINDSTONE_HEIGHT = 166;

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(ExtractResultPayload.ID,
            (payload, context) -> ClientController.handleResult(payload));

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof GrindstoneScreen grindstoneScreen)) {
                return;
            }

            int left = (scaledWidth - GRINDSTONE_WIDTH) / 2;
            int top = (scaledHeight - GRINDSTONE_HEIGHT) / 2;
            int buttonX = Math.max(4, left - 80);

            ButtonWidget pick = ButtonWidget.builder(
                    Text.translatable("grindstone_disenchantment.button.pick"),
                    ignored -> {
                        ItemStack first = grindstoneScreen.getScreenHandler().getSlot(0).getStack();
                        ItemStack source = first;
                        if (source.isEmpty() || EnchantmentHelper.getEnchantments(source).isEmpty()) {
                            ClientController.handleResult(new ExtractResultPayload(
                                ExtractResultPayload.INVALID, 0));
                            return;
                        }
                        client.setScreenAndRender(new EnchantmentSelectionScreen(grindstoneScreen,
                            grindstoneScreen.getScreenHandler().syncId, source.copy()));
                    })
                .dimensions(buttonX, top + 4, 76, 20)
                .build();
            Screens.getWidgets(screen).add(pick);

            ButtonWidget split = ButtonWidget.builder(
                    Text.translatable("grindstone_disenchantment.button.split"),
                    ignored -> ClientController.split(grindstoneScreen))
                .dimensions(buttonX, top + 28, 76, 20)
                .build();
            Screens.getWidgets(screen).add(split);

            ButtonWidget all = ButtonWidget.builder(
                    Text.translatable("grindstone_disenchantment.button.all"),
                    ignored -> ClientController.all(grindstoneScreen))
                .dimensions(buttonX, top + 52, 76, 20)
                .build();
            Screens.getWidgets(screen).add(all);

            ScreenEvents.afterExtract(screen).register((ignored, graphics, mouseX, mouseY, tickProgress) -> {
                Text status = ClientController.status();
                if (status == null) {
                    return;
                }
                graphics.createNewRootLayer();
                TextRenderer renderer = client.textRenderer;
                int textWidth = Math.max(40, Math.min(140, scaledWidth - buttonX - 8));
                var lines = renderer.wrapLines(status, textWidth);
                int statusY = top + 78;
                for (int i = 0; i < lines.size(); i++) {
                    graphics.drawTextWithShadow(renderer, lines.get(i), buttonX,
                        statusY + i * renderer.fontHeight, 0xFFFFFF55);
                }
            });
        });
    }
}
