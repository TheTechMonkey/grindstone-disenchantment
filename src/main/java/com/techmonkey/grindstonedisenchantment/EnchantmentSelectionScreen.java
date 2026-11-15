package com.techmonkey.grindstonedisenchantment;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public final class EnchantmentSelectionScreen extends Screen {
    private final Screen parent;
    private final int syncId;
    private final List<Choice> choices;

    public EnchantmentSelectionScreen(Screen parent, int syncId, ItemStack source) {
        super(Text.translatable("grindstone_disenchantment.screen.choose"));
        this.parent = parent;
        this.syncId = syncId;
        this.choices = new ArrayList<>();
        for (var entry : EnchantmentHelper.getEnchantments(source).getEnchantmentEntries()) {
            RegistryEntry<Enchantment> enchantment = entry.getKey();
            choices.add(new Choice(enchantment.getIdAsString(),
                Enchantment.getName(enchantment, entry.getIntValue())));
        }
    }

    @Override
    protected void init() {
        int buttonWidth = 220;
        int x = (width - buttonWidth) / 2;
        int y = 42;
        for (Choice choice : choices) {
            addDrawableChild(ButtonWidget.builder(choice.name(), ignored -> {
                ClientController.extract(syncId, choice.id());
                client.setScreenAndRender(parent);
            }).dimensions(x, y, buttonWidth, 20).build());
            y += 24;
        }
        addDrawableChild(ButtonWidget.builder(
            Text.translatable("grindstone_disenchantment.button.cancel"),
            ignored -> close()).dimensions(x, Math.min(height - 28, y + 8), buttonWidth, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 18, 0xFFFFFF);
    }

    @Override
    public void close() {
        client.setScreenAndRender(parent);
    }

    private record Choice(String id, Text name) {
    }
}
