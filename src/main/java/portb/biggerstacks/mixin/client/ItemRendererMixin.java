/*
 * Copyright (c) PORTB 2025
 *
 * Licensed under GNU LGPL v3
 * https://www.gnu.org/licenses/lgpl-3.0.txt
 */

package portb.biggerstacks.mixin.client;

import com.llamalad7.mixinextras.injector.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import portb.biggerstacks.config.ClientConfig;

import java.math.BigDecimal;
import java.math.MathContext;
import java.text.DecimalFormat;

import static portb.biggerstacks.Constants.*;

@Mixin(GuiGraphics.class)
public abstract class ItemRendererMixin
{
    private static final DecimalFormat BILLION_FORMAT = new DecimalFormat("#.##B");
    private static final DecimalFormat MILLION_FORMAT = new DecimalFormat("#.##M");
    private static final DecimalFormat THOUSAND_FORMAT = new DecimalFormat("#.##K");

    private static String getStringForBigStackCount(int count)
    {
        if (ClientConfig.enableNumberShortening.get())
        {
            var decimal = new BigDecimal(count).round(new MathContext(3)); //pinnacle of over engineering

            var value = decimal.doubleValue();

            if (value >= ONE_BILLION)
            {
                return BILLION_FORMAT.format(value / ONE_BILLION);
            }
            else if (value >= ONE_MILLION)
            {
                return MILLION_FORMAT.format(value / ONE_MILLION);
            }
            else if (value > ONE_THOUSAND)
            {
                return THOUSAND_FORMAT.format(value / ONE_THOUSAND);
            }
        }

        return String.valueOf(count);
    }

    private static double calculateStringScale(Font font, String countString)
    {
        var width = font.width(countString);

        if (width < 16)
        {
            return 1.0;
        }
        else
        {
            return 16.0 / width;
        }
    }

    // region "delete" all the vanilla item count rendering
    // These wrap rather than @Redirect the calls. Only one mod can redirect a call, so another mod redirecting
    // drawString (e.g. to recolour the count) used to crash the game. Wrappers stack on top of redirects.
    @WrapWithCondition(method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V"))
    private boolean skipVanillaTranslate(PoseStack instance, float x, float y, float z)
    {
        return false;
    }

    @WrapOperation(method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)I"))
    private int skipVanillaCount(GuiGraphics instance, Font font, String text, int x, int y, int colour, boolean shadow, Operation<Integer> original)
    {
        return 0;
    }
    //endregion

    //Inject the new text rendering. This targets popPose so that it doesn't depend on the drawString call
    //that other mods like to modify.
    @Inject(method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V"))
    private void renderText(Font font, ItemStack itemStack, int x, int y, String alternateCount, CallbackInfo ci)
    {
        //same condition vanilla uses to decide whether to draw a count
        if (itemStack.getCount() == 1 && alternateCount == null)
        {
            return;
        }

        var poseStack = ((GuiGraphics) (Object) this).pose();

        String text = alternateCount == null ? getStringForBigStackCount(itemStack.getCount()) : alternateCount;

        float scale = (float) calculateStringScale(font, text);
        float inverseScale = 1 / scale;
        float xTransform = (x + 16) * inverseScale - font.width(text) + 1;
        float yTransform = (y + 16) * inverseScale - font.lineHeight + 2;

        poseStack.scale(scale, scale, 1);
        poseStack.translate(xTransform, yTransform, 200);

        MultiBufferSource.BufferSource bufferSource = MultiBufferSource.immediate(Tesselator.getInstance().getBuilder());
        font.drawInBatch(
                text,
                /*pX*/ 0, //translation is done by poseStack. Doing it here just makes it harder.
                /*pY*/ 0,
                /*pColor*/ 16777215,
                /*pDropShadow*/ true,
                /*pMatrix*/ poseStack.last().pose(),
                /*pBufferSource*/ bufferSource,
                /*pTransparent*/ Font.DisplayMode.NORMAL,
                /*pBackgroundColour*/ 0,
                /*pPackedLightCoords*/ 15728880
        );

        bufferSource.endBatch();
    }
}
