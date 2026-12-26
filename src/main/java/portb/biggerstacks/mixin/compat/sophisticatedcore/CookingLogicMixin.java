/*
 * Copyright (c) Bigger Stacks fork contributors 2026
 *
 * Licensed under GNU LGPL v3
 * https://www.gnu.org/licenses/lgpl-3.0.txt
 */

package portb.biggerstacks.mixin.compat.sophisticatedcore;

import net.p3pp3rf1y.sophisticatedcore.upgrades.cooking.CookingLogic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import portb.biggerstacks.util.SlotLimitHelper;

@Mixin(CookingLogic.class)
public class CookingLogicMixin
{
    /**
     * Raises the hard coded output limit of cooking upgrades.
     * <p>
     * Sophisticated Core 1.5.x overloads canSmelt, and the 64 moved from one overload to the other. Matching by name
     * only handles both the old and new layout, which a single transformer descriptor could not.
     */
    @ModifyConstant(method = "canSmelt", constant = @Constant(intValue = 64), remap = false, require = 0)
    private int biggerstacks_increaseOutputLimit(int value)
    {
        return SlotLimitHelper.getNewStackSize();
    }
}
