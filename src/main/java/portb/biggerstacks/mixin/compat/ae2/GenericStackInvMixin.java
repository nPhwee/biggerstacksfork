/*
 * Copyright (c) PORTB 2023
 *
 * Licensed under GNU LGPL v3
 * https://www.gnu.org/licenses/lgpl-3.0.txt
 */

package portb.biggerstacks.mixin.compat.ae2;

import appeng.api.stacks.AEKeyType;
import appeng.helpers.externalstorage.GenericStackInv;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import portb.biggerstacks.util.SlotLimitHelper;

@Mixin(GenericStackInv.class)
public class GenericStackInvMixin
{
    @Inject(method = "getCapacity", at = @At("RETURN"), cancellable = true, remap = false)
    private void increaseStackCapacity(AEKeyType space, CallbackInfoReturnable<Long> cir)
    {
        // Only ever raise the capacity. Inventories without an explicit capacity, such as pattern encoding slots,
        // report Long.MAX_VALUE, and lowering that clamps the amounts written into patterns.
        if (space == AEKeyType.items())
        {
            long newStackSize = SlotLimitHelper.getNewStackSize();

            if (cir.getReturnValue() < newStackSize)
            {
                cir.setReturnValue(newStackSize);
            }
        }
    }
}
