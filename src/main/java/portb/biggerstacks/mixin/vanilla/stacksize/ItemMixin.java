/*
 * Copyright (c) PORTB 2025
 *
 * Licensed under GNU LGPL v3
 * https://www.gnu.org/licenses/lgpl-3.0.txt
 */

package portb.biggerstacks.mixin.vanilla.stacksize;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import portb.biggerstacks.util.ItemStackSizeHelper;

@Mixin(Item.class)
public class ItemMixin
{
    //the stack size the item was registered with, before any rules
    @Shadow
    @Final
    private int maxStackSize;

    /**
     * Vanilla only allows enchanting items with a max stack size of 1, so rules that made equipment stackable also made
     * it unenchantable. Allow it again, one item at a time.
     */
    @Inject(method = "isEnchantable", at = @At("RETURN"), cancellable = true)
    private void allowStackableEquipment(ItemStack stack, CallbackInfoReturnable<Boolean> returnInfo)
    {
        if (!returnInfo.getReturnValueZ() && stack.getCount() == 1 && maxStackSize == 1 &&
                ((Item) (Object) this).isDamageable(stack))
        {
            returnInfo.setReturnValue(true);
        }
    }

    /**
     * Increases the maximum stack size
     */
    @Inject(method = "getMaxStackSize",
            at = @At("RETURN"),
            cancellable = true)
    private void increaseStackLimit(CallbackInfoReturnable<Integer> returnInfo)
    {
        ItemStackSizeHelper.applyStackSizeToItem(((Item) (Object) this), returnInfo);
    }
}
