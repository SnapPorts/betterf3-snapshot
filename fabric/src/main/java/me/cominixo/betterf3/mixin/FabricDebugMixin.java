package me.cominixo.betterf3.mixin;

import java.util.Collections;
import java.util.List;
import me.cominixo.betterf3.config.GeneralOptions;
import me.cominixo.betterf3.utils.DebugRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Debug Lambda Mixin.
 */
@Mixin(DebugScreenOverlay.class)
@SuppressWarnings("NullAway.Init")
public abstract class FabricDebugMixin {

    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    @Final
    private Font font;

    /**
     * Renders BetterF3 debug text on the left and right sides of the screen.
     *
     * @param graphics Draw Context
     * @param ci       Callback info
     */
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    public void drawText(final GuiGraphicsExtractor graphics, final CallbackInfo ci) {
        if (GeneralOptions.disableMod || !this.minecraft.debugEntries.isOverlayVisible()) {
            return;
        }
        if (!this.minecraft.isGameLoadFinished()
                || (this.minecraft.gui.hud.isHidden() && this.minecraft.gui.screen() == null)) {
            return;
        }

        graphics.pose().pushMatrix();
        graphics.pose().scale((float) GeneralOptions.fontScale, (float) GeneralOptions.fontScale);
        final List<Component> leftList =
                DebugRenderer.newText(this.minecraft, true, Collections.emptyList(), Collections.emptyList());
        DebugRenderer.drawLeftText(leftList, graphics, this.minecraft, this.font, null);

        final List<Component> rightList =
                DebugRenderer.newText(this.minecraft, false, Collections.emptyList(), Collections.emptyList());
        DebugRenderer.drawRightText(rightList, graphics, this.minecraft, this.font, null);
        graphics.pose().popMatrix();

        ci.cancel();
    }
}
