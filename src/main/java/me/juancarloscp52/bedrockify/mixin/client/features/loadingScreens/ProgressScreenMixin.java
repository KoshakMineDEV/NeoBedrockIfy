package me.juancarloscp52.bedrockify.mixin.client.features.loadingScreens;

import me.juancarloscp52.bedrockify.client.BedrockifyClient;
import me.juancarloscp52.bedrockify.client.features.loadingScreens.LoadingScreenWidget;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ProgressScreen.class)
public class ProgressScreenMixin extends Screen {


    @Shadow private Component task;
    @Shadow private int progress;
    protected ProgressScreenMixin(Component title) {
        super(title);
    }

    /**
     * Renders the loading screen widgets with progress bar if necessary.
     */
    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screen/Screen;render(Lnet/minecraft/client/gui/DrawContext;IIF)V"), cancellable = true)
    public void renderLoadScreen(GuiGraphics context, int mouseX, int mouseY, float delta, CallbackInfo info) {
        if(!BedrockifyClient.getInstance().settings.isLoadingScreenEnabled()){
            return;
        }
        super.render(context, mouseX, mouseY, delta);
        if (title != null) {
            if (this.task != null && this.progress != 0) {
                LoadingScreenWidget.getInstance().render(context, minecraft.getWindow().getGuiScaledWidth() / 2, minecraft.getWindow().getGuiScaledHeight() / 2, this.title, this.task, this.progress);
            } else {
                LoadingScreenWidget.getInstance().render(context, minecraft.getWindow().getGuiScaledWidth() / 2, minecraft.getWindow().getGuiScaledHeight() / 2, this.title, null, -1);
            }
        } else if (this.task != null && this.progress != 0) {
            LoadingScreenWidget.getInstance().render(context, minecraft.getWindow().getGuiScaledWidth() / 2, minecraft.getWindow().getGuiScaledHeight() / 2, this.task, null, this.progress);
        } else {
            LoadingScreenWidget.getInstance().render(context, minecraft.getWindow().getGuiScaledWidth() / 2, minecraft.getWindow().getGuiScaledHeight() / 2, Component.literal(""), null, -1);
        }

        info.cancel();
    }

}
