package me.juancarloscp52.bedrockify.mixin.client.features.editionBranding;

import me.juancarloscp52.bedrockify.client.BedrockifyClient;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LogoRenderer.class)
public class LogoDrawerMixin {

    @Shadow @Final public static ResourceLocation MINECRAFT_EDITION;

    @Redirect(method = "renderLogo(Lnet/minecraft/client/gui/GuiGraphics;IFI)V", at= @At(value = "INVOKE",target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIFFIIII)V",ordinal = 1))
    public void drawTexture(GuiGraphics drawContext, ResourceLocation texture, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight){
        if(!BedrockifyClient.getInstance().settings.hideEditionBranding){
            drawContext.blit(MINECRAFT_EDITION, x, y, u, v, width, height, textureWidth, textureHeight);
        }
    }

}
