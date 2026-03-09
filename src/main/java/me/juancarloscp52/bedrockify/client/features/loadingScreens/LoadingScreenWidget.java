package me.juancarloscp52.bedrockify.client.features.loadingScreens;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;


public class LoadingScreenWidget {

    private static LoadingScreenWidget instance = null;
    private static final int TIPS_NUM = 107;
    private final ResourceLocation WIDGET_TEXTURE = ResourceLocation.fromNamespaceAndPath("bedrockify", "textures/gui/bedrockify_widgets.png");
    private Component tip;
    private static final List<Integer> EXCLUDED_TIPS = Lists.asList(15,new Integer[]{23,28,29,32,33,34,35,62});
    private long lastTipUpdate = 0;
    private final ExternalLoadingTips externalLoadingTips;
    private final LogoRenderer logoDrawer;

    private LoadingScreenWidget() {
        externalLoadingTips = ExternalLoadingTips.loadSettings();
        externalLoadingTips.saveSettings();
        logoDrawer = new LogoRenderer(false);
    }

    public static LoadingScreenWidget getInstance() {
        if (instance == null) {
            instance = new LoadingScreenWidget();
        }
        return instance;
    }

    /**
     * Retrieve a loading screen tip. This tip will change every 6 seconds.
     * @return Text with the current tip.
     */
    private Component getTip() {
        if (tip == null || System.currentTimeMillis() - lastTipUpdate > 6000) {

            int random = new Random().nextInt(TIPS_NUM+1)+1;
            if((random>TIPS_NUM || externalLoadingTips.alwaysExternalTips)&& externalLoadingTips.externalLoadingTips.length>0){
                random = new Random().nextInt(externalLoadingTips.externalLoadingTips.length);
                tip = Component.literal(externalLoadingTips.externalLoadingTips[random]);
            }else{
                if(EXCLUDED_TIPS.contains(random))
                    return getTip();
                tip = Component.translatable("bedrockify.loadingTips." + random);
            }
            lastTipUpdate = System.currentTimeMillis();
        }
        return tip;
    }

    /**
     * Renders the bedrockify loading screen.
     * @param drawContext Current draw context.
     * @param width window width
     * @param height window height
     * @param title Title of the loading screen.
     * @param message Message of the loading screen. Set to null to use a random tip.
     * @param progress Loading screen progress. Set to -1 is the screen has no progress bar.
     */
    public void render(GuiGraphics drawContext, int width, int height, Component title, Component message, int progress) {
        Minecraft client = Minecraft.getInstance();

        logoDrawer.renderLogo(drawContext,client.getWindow().getGuiScaledWidth(),1,(height/2) - (89 / 2));
        renderLoadingWidget(drawContext, width, height);

        Font textRenderer = Minecraft.getInstance().font;
        drawContext.drawString(textRenderer, title, width - textRenderer.width(title) / 2, height - 9 / 2 - 32, 76 + (76 << 8) + (76 << 16),false);
        renderTextBody(drawContext, width, height, message, textRenderer);

        if (progress >= 0) {
            renderLoadingBar(drawContext, width, height, progress);
        }
    }

    private void renderLoadingWidget(GuiGraphics drawContext, int x, int y) {
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        drawContext.blit(WIDGET_TEXTURE, x - 256 / 2, y - 89 / 2, 0, 0, 256, 89);
    }


    private void renderTextBody(GuiGraphics drawContext, int x, int y, Component message, Font textRenderer) {
        if (message == null)
            message = getTip();
        List<FormattedCharSequence> text = textRenderer.split(message, 230);
        int maxLineWidth = getMaxLineWidth(textRenderer, text);
        for (int i = 0; i < 4 && i < text.size(); i++) {
            drawContext.drawString(textRenderer, text.get(i), x - maxLineWidth / 2, y - 15 + (i * 9), 16777215,false);
        }

    }

    private int getMaxLineWidth(Font textRenderer, List<FormattedCharSequence> text) {
        int maxLineWidth = 0;
        for (int i = 0; i < 4 && i < text.size(); i++) {
            int lineWidth = textRenderer.width(text.get(i));
            if (lineWidth > maxLineWidth)
                maxLineWidth = lineWidth;
        }
        return maxLineWidth;
    }


    private void renderLoadingBar(GuiGraphics drawContext, int x, int y, int progress) {
        int barProgress = (int) ((Mth.clamp(progress,0,100)/100.0f) * 223.0f);
        drawContext.blit(WIDGET_TEXTURE, x - 111, y + 26, 0, 89, 222, 5);
        if (barProgress > 0)
            drawContext.blit(WIDGET_TEXTURE, x - 111, y + 26, 0, 94, barProgress, 5);
    }

}
