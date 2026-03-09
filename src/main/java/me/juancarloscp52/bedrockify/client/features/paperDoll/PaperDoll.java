package me.juancarloscp52.bedrockify.client.features.paperDoll;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import me.juancarloscp52.bedrockify.client.BedrockifyClient;
import me.juancarloscp52.bedrockify.client.BedrockifyClientSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Arrays;

public class PaperDoll {
    private final Minecraft client;
    private final int size = 20;
    private int posY = 60;
    private long lastTimeShown = 0;
    private BedrockifyClientSettings settings;
    /**
     * Uses in method <code>drawPaperDoll</code>; the custom shading vectors.
     *
     * @see com.mojang.blaze3d.platform.Lighting#setupForFlatItems
     * @see RenderSystem#setupGuiFlatDiffuseLighting
     */
    private static final Vector3f FLAT_LIT_VEC1 = (new Vector3f(0.2F, 0.5F, -0.7F)).normalize();
    private static final Vector3f FLAT_LIT_VEC2 = (new Vector3f(-0.2F, 0.5F, 0.7F)).normalize();
    public PaperDoll(Minecraft client) {
        this.client = client;
    }

    private static final boolean supportsCrawling = Arrays.stream(Pose.values()).anyMatch(pose -> pose.name().equals("CRAWLING"));
    /**
     * Render the player at the top left of the screen.
     * The player will be rendered only when the player is not riding another entity, and it is sneaking, running, using elytra, using an item, underwater, or using a shield.
     */
    public void renderPaperDoll(GuiGraphics drawContext) {
        settings = BedrockifyClient.getInstance().settings;
        if (!settings.isShowPaperDollEnabled())
            return;

        //Determine the position of the doll depending on the position of the overlay text.
        int textPosY = settings.getPositionHUDHeight();
        if (textPosY >= 2 * size + 10) {
            posY = textPosY - 5;
        } else {
            posY = textPosY + size * 2 + 5;
            if (settings.getFPSHUDoption()==2)
                posY += 10;
            if (settings.isShowPositionHUDEnabled())
                posY += 10;
        }

        if (client.player != null) {
            //If the player does an action that must show the player entity gui, set the counter to the current time.
            if (client.player.isShiftKeyDown() || client.player.isUnderWater() || client.player.getPose().equals(Pose.SWIMMING) || client.player.isSprinting() || client.player.getAbilities().flying || client.player.isFallFlying() || client.player.isBlocking() || client.player.isUsingItem() || (supportsCrawling && client.player.getPose() == Pose.valueOf("CRAWLING")))
                lastTimeShown = System.currentTimeMillis();

            // If the difference between the current game ticks and showTicks is less than 100 ticks, draw the player entity.
            if ((!client.player.isHandsBusy() && !client.player.isSleeping() && System.currentTimeMillis() - lastTimeShown < 2000))
                drawPaperDoll(drawContext);
        }
    }

    /**
     * Draw the player entity in the specified position on screen.
     */
    private void drawPaperDoll(GuiGraphics drawContext) {
        LocalPlayer player = client.player;
        if (player == null)
            return;

        PoseStack matrixStack = drawContext.pose();
        matrixStack.pushPose();

        int renderPosY = posY;
        // If the player is elytra flying, the entity must be manually centered depending on the pitch.
        if (player.isFallFlying())
            renderPosY = posY - Mth.ceil(size * 2 * toMaxAngleRatio(player.getXRot()));
        // If the player is swimming, the entity must also be centered in the Y axis.
        else if (player.isSwimming()) {
            renderPosY = posY - size;
        }

        // Position the entity on screen.
        int posX = 30;
        int safeArea = settings.overlayIgnoresSafeArea? 0 : settings.getScreenSafeArea();
        matrixStack.translate(posX + safeArea, renderPosY + safeArea, 0);
        matrixStack.scale((float) size, (float) size, -(float) size);
        Quaternionf quaternion = new Quaternionf().rotateZ((float)Math.PI);
        matrixStack.mulPose(quaternion);

        // Store previous entity rotations.
        float bodyYaw = player.yBodyRot;
        float yaw = player.getYRot();
        float headYaw = player.yHeadRot;


        // Set the entity desired rotation for drawing.
        float angle = 145;
        if (player.isFallFlying() || player.isBlocking()) {
            player.yHeadRot = angle;
        } else {
            player.setYRot(headYaw - bodyYaw + angle);
            player.yHeadRot = player.getYRot();
        }
        player.yBodyRot = angle;

        // Set up shading.
        RenderSystem.setupGuiFlatDiffuseLighting(FLAT_LIT_VEC1, FLAT_LIT_VEC2);

        // Draw the entity.
        EntityRenderDispatcher entityRenderDispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        entityRenderDispatcher.setRenderShadow(false);
        MultiBufferSource.BufferSource immediate = Minecraft.getInstance().renderBuffers().bufferSource();
        RenderSystem.runAsFancy(() -> entityRenderDispatcher.render(player, 0, 0, 0, 0.0F, 1.0F, matrixStack, immediate, 0xF000F0));
        immediate.endBatch();
        entityRenderDispatcher.setRenderShadow(true);

        // Restore previous entity rotations.
        player.yBodyRot = bodyYaw;
        player.setYRot(yaw);
        player.yHeadRot = headYaw;

        matrixStack.popPose();

        // Restore shading.
        Lighting.setupFor3DItems();
    }

    private float toMaxAngleRatio(float angle) {
        return (90 + angle) / 180;
    }

}
