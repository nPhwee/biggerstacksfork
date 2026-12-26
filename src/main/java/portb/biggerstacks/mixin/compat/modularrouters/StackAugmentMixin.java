/*
 * Copyright (c) Bigger Stacks fork contributors 2026
 *
 * Licensed under GNU LGPL v3
 * https://www.gnu.org/licenses/lgpl-3.0.txt
 */

package portb.biggerstacks.mixin.compat.modularrouters;

import me.desht.modularrouters.item.augment.StackAugment;
import me.desht.modularrouters.item.module.ModuleItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import portb.biggerstacks.config.ServerConfig;
import portb.biggerstacks.util.ModularRoutersHelper;
import portb.biggerstacks.util.SlotLimitHelper;

/**
 * A module with stack augments ignores the router's stack upgrades, and six augments only reach 64 items
 */
@Mixin(StackAugment.class)
public class StackAugmentMixin
{
    @Inject(method = "getMaxAugments", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
    private void increaseMaxAugments(ModuleItem moduleType, CallbackInfoReturnable<Integer> returnInfo)
    {
        //0 means the module doesn't accept this augment
        if (returnInfo.getReturnValue() > 0 && ServerConfig.get().increaseTransferRate.get())
        {
            returnInfo.setReturnValue(ModularRoutersHelper.getMaxStackUpgrades());
        }
    }

    //the tooltip
    @ModifyConstant(method = "getExtraInfo", constant = @Constant(intValue = 64), remap = false, require = 0)
    private int increaseDisplayedLimit(int value)
    {
        return SlotLimitHelper.getNewStackSize();
    }
}
