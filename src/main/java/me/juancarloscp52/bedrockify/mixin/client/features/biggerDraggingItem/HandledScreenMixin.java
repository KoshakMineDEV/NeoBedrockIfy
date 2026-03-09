package me.juancarloscp52.bedrockify.mixin.client.features.biggerDraggingItem;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import me.juancarloscp52.bedrockify.client.BedrockifyClient;
import me.juancarloscp52.bedrockify.client.BedrockifyClientSettings;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AbstractContainerScreen.class)
public abstract class HandledScreenMixin {


    @Shadow protected int leftPos;

    @Shadow protected abstract void renderFloatingItem(GuiGraphics context, ItemStack stack, int x, int y, String amountText);

    @Redirect(method = "render", at= @At(value = "INVOKE",target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderFloatingItem(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V"))
    private void drawBiggerItem(AbstractContainerScreen instance, GuiGraphics drawContext, ItemStack stack, int xPosition, int yPosition, String amountText){
        BedrockifyClientSettings settings = BedrockifyClient.getInstance().settings;
        if(!settings.isBiggerIconsEnabled()){
            this.renderFloatingItem(drawContext,stack, xPosition, yPosition, amountText);
            return;
        }
        PoseStack matrices = drawContext.pose();
        matrices.pushPose();
        float multiplier = 1.3f;
        matrices.scale(multiplier,multiplier,multiplier);
        RenderSystem.applyModelViewMatrix();
        this.renderFloatingItem(drawContext, stack, Mth.ceil(xPosition/multiplier)-2, Mth.ceil(yPosition/multiplier)-2, amountText);
        matrices.popPose();
        RenderSystem.applyModelViewMatrix();
    }

}
