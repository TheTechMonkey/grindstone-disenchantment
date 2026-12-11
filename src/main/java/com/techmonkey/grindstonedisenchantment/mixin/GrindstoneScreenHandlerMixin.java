package com.techmonkey.grindstonedisenchantment.mixin;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.GrindstoneScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GrindstoneScreenHandler.class)
public abstract class GrindstoneScreenHandlerMixin {
    @Inject(
        method = "<init>(ILnet/minecraft/entity/player/PlayerInventory;Lnet/minecraft/screen/ScreenHandlerContext;)V",
        at = @At("RETURN")
    )
    private void grindstoneDisenchantment$allowBooksInLowerSlot(
            int syncId, PlayerInventory inventory, ScreenHandlerContext context, CallbackInfo ci) {
        GrindstoneScreenHandler handler = (GrindstoneScreenHandler) (Object) this;
        Slot original = handler.slots.get(1);
        Slot replacement = new Slot(original.inventory, original.getIndex(), original.x, original.y, Slot.Type.INPUT) {
            @Override
            public boolean canInsert(ItemStack stack) {
                return stack.is(Items.BOOK)
                    || stack.isDamageable()
                    || !EnchantmentHelper.getEnchantments(stack).isEmpty();
            }
        };
        replacement.id = original.id;
        handler.slots.set(1, replacement);
    }
}
