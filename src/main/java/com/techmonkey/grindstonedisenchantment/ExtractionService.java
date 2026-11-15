package com.techmonkey.grindstonedisenchantment;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.EnchantmentTags;
import net.minecraft.screen.GrindstoneScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public final class ExtractionService {
    private static final int SOURCE = 0;
    private static final int BOOKS = 1;

    private ExtractionService() {
    }

    public static void handle(ServerPlayerEntity player, ExtractRequestPayload request) {
        if (!(player.currentScreenHandler instanceof GrindstoneScreenHandler handler)
                || handler.syncId != request.syncId()) {
            reply(player, ExtractResultPayload.INVALID, 0);
            return;
        }

        ItemStack source = handler.getSlot(SOURCE).getStack();
        if (source.isEmpty() || !hasAnyEnchantments(source)) {
            reply(player, ExtractResultPayload.INVALID, 0);
            return;
        }
        if (!hasBlankBook(handler)) {
            reply(player, ExtractResultPayload.NO_BOOKS, 0);
            return;
        }

        if (request.mode() == ExtractRequestPayload.MODE_ALL) {
            extractAll(player, handler, source);
            return;
        }
        if (request.mode() != ExtractRequestPayload.MODE_SPLIT
                && request.mode() != ExtractRequestPayload.MODE_PICK) {
            reply(player, ExtractResultPayload.INVALID, 0);
            return;
        }

        Identifier selectedId = request.mode() == ExtractRequestPayload.MODE_SPLIT
            ? null
            : Identifier.tryParse(request.enchantmentId());
        if (request.mode() == ExtractRequestPayload.MODE_PICK && selectedId == null) {
            reply(player, ExtractResultPayload.NOT_FOUND, 0);
            return;
        }

        int extracted = 0;
        int stopStatus = ExtractResultPayload.COMPLETE;
        int maxExtractions = selectedId == null ? countRemovable(source) : 1;
        while (extracted < maxExtractions) {
            RegistryEntry<Enchantment> enchantment = selectedId == null
                ? firstRemovable(source)
                : findRemovable(source, selectedId);
            if (enchantment == null) {
                stopStatus = extracted == 0 ? ExtractResultPayload.NOT_FOUND : ExtractResultPayload.COMPLETE;
                break;
            }
            if (!hasBlankBook(handler)) {
                stopStatus = ExtractResultPayload.NO_BOOKS;
                break;
            }

            int level = EnchantmentHelper.getEnchantments(source).getLevel(enchantment);
            ItemStack updatedSource = removeEnchantment(source, enchantment);
            if (EnchantmentHelper.getEnchantments(updatedSource).getLevel(enchantment) > 0) {
                stopStatus = ExtractResultPayload.INVALID;
                break;
            }
            ItemStack output = makeBook(enchantment, level);
            ItemStack blankBooks = handler.getSlot(BOOKS).getStack();
            blankBooks.decrement(1);
            if (!player.getInventory().insertStack(output)) {
                if (blankBooks.isEmpty()) {
                    handler.getSlot(BOOKS).setStack(new ItemStack(Items.BOOK));
                } else {
                    blankBooks.increment(1);
                }
                stopStatus = ExtractResultPayload.NO_SPACE;
                break;
            }

            source = updatedSource;
            handler.getSlot(SOURCE).setStack(source);
            extracted++;

            if (selectedId != null) {
                break;
            }
        }

        player.getInventory().markDirty();
        handler.sendContentUpdates();
        if (extracted == 0) {
            if (stopStatus == ExtractResultPayload.COMPLETE) {
                stopStatus = ExtractResultPayload.NONE;
            }
            reply(player, stopStatus, 0);
        } else if (firstRemovable(source) != null && stopStatus == ExtractResultPayload.NO_BOOKS) {
            reply(player, ExtractResultPayload.PARTIAL, extracted);
        } else if (firstRemovable(source) != null && stopStatus == ExtractResultPayload.NO_SPACE) {
            reply(player, ExtractResultPayload.NO_SPACE, extracted);
        } else {
            reply(player, ExtractResultPayload.COMPLETE, extracted);
        }
    }

    private static void extractAll(ServerPlayerEntity player, GrindstoneScreenHandler handler,
            ItemStack source) {
        ItemEnchantmentsComponent enchantments = EnchantmentHelper.getEnchantments(source);
        ItemEnchantmentsComponent.Builder extractedBuilder = new ItemEnchantmentsComponent.Builder(
            ItemEnchantmentsComponent.DEFAULT);
        ItemEnchantmentsComponent.Builder remainingBuilder = new ItemEnchantmentsComponent.Builder(
            enchantments);
        int extracted = 0;

        for (var entry : enchantments.getEnchantmentEntries()) {
            if (isRemovable(entry.getKey())) {
                extractedBuilder.add(entry.getKey(), entry.getIntValue());
                extracted++;
            }
        }

        if (extracted == 0) {
            reply(player, ExtractResultPayload.NONE, 0);
            return;
        }

        remainingBuilder.remove(ExtractionService::isRemovable);
        ItemEnchantmentsComponent remainingEnchantments = remainingBuilder.build();
        ItemStack updatedSource = setEnchantments(source, remainingEnchantments);
        ItemStack output = makeBook(extractedBuilder.build());

        ItemStack blankBooks = handler.getSlot(BOOKS).getStack();
        blankBooks.decrement(1);
        if (!player.getInventory().insertStack(output)) {
            if (blankBooks.isEmpty()) {
                handler.getSlot(BOOKS).setStack(new ItemStack(Items.BOOK));
            } else {
                blankBooks.increment(1);
            }
            reply(player, ExtractResultPayload.NO_SPACE, 0);
            return;
        }

        handler.getSlot(SOURCE).setStack(updatedSource);
        player.getInventory().markDirty();
        handler.sendContentUpdates();
        reply(player, ExtractResultPayload.COMPLETE, extracted);
    }

    private static boolean hasBlankBook(GrindstoneScreenHandler handler) {
        return handler.getSlot(BOOKS).getStack().is(Items.BOOK);
    }

    private static boolean hasAnyEnchantments(ItemStack stack) {
        return !EnchantmentHelper.getEnchantments(stack).isEmpty();
    }

    private static RegistryEntry<Enchantment> firstRemovable(ItemStack stack) {
        for (var entry : EnchantmentHelper.getEnchantments(stack).getEnchantmentEntries()) {
            if (isRemovable(entry.getKey())) {
                return entry.getKey();
            }
        }
        return null;
    }

    private static int countRemovable(ItemStack stack) {
        int count = 0;
        for (var entry : EnchantmentHelper.getEnchantments(stack).getEnchantmentEntries()) {
            if (isRemovable(entry.getKey())) {
                count++;
            }
        }
        return count;
    }

    private static RegistryEntry<Enchantment> findRemovable(ItemStack stack, Identifier id) {
        for (var entry : EnchantmentHelper.getEnchantments(stack).getEnchantmentEntries()) {
            if (entry.getKey().matchesId(id) && isRemovable(entry.getKey())) {
                return entry.getKey();
            }
        }
        return null;
    }

    private static boolean isRemovable(RegistryEntry<Enchantment> enchantment) {
        return ToolsConfig.allowCurses() || !enchantment.isIn(EnchantmentTags.CURSE);
    }

    private static ItemStack makeBook(RegistryEntry<Enchantment> enchantment, int level) {
        ItemEnchantmentsComponent.Builder builder = new ItemEnchantmentsComponent.Builder(
            ItemEnchantmentsComponent.DEFAULT);
        builder.add(enchantment, level);
        return makeBook(builder.build());
    }

    private static ItemStack makeBook(ItemEnchantmentsComponent enchantments) {
        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
        book.set(DataComponentTypes.STORED_ENCHANTMENTS, enchantments);
        return book;
    }

    private static ItemStack removeEnchantment(ItemStack original,
            RegistryEntry<Enchantment> removed) {
        ItemStack remaining = original.copy();
        ItemEnchantmentsComponent.Builder builder = new ItemEnchantmentsComponent.Builder(
            EnchantmentHelper.getEnchantments(remaining));
        builder.remove(removed::equals);
        return setEnchantments(remaining, builder.build());
    }

    private static ItemStack setEnchantments(ItemStack original,
            ItemEnchantmentsComponent enchantments) {
        ItemStack remaining = original.copy();
        EnchantmentHelper.set(remaining, enchantments);

        if (remaining.is(Items.ENCHANTED_BOOK) && enchantments.isEmpty()) {
            remaining = remaining.copyComponentsToNewStack(Items.BOOK, remaining.getCount());
        }

        remaining.remove(DataComponentTypes.REPAIR_COST);
        return remaining;
    }

    private static void reply(ServerPlayerEntity player, int status, int extracted) {
        ServerPlayNetworking.send(player, new ExtractResultPayload(status, extracted));
    }
}
