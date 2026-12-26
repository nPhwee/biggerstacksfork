/*
 * Copyright (c) Bigger Stacks fork contributors 2026
 *
 * Licensed under GNU LGPL v3
 * https://www.gnu.org/licenses/lgpl-3.0.txt
 */

package portb.biggerstacks.mixin.vanilla;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.RecordItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RecordItem.class)
public class RecordItemMixin
{
    /**
     * Vanilla copies the whole held stack into the jukebox but only removes one disc from the player, which
     * duplicates discs once they can stack. See MC-271291.
     */
    @ModifyExpressionValue(method = "useOn",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;copy()Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack biggerstacks_insertSingleDisc(ItemStack stack)
    {
        return stack.copyWithCount(1);
    }
}
