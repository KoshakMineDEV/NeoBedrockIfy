package me.juancarloscp52.bedrockify.mixin.client.features.sheepColors;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import me.juancarloscp52.bedrockify.client.BedrockifyClient;
import me.juancarloscp52.bedrockify.client.features.sheepColors.SheepSkinResource;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.SheepModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.SheepFurLayer;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.DyeColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SheepFurLayer.class)
public abstract class SheepWoolFeatureRendererMixin extends RenderLayer<Sheep, SheepModel<Sheep>> {
    public SheepWoolFeatureRendererMixin(RenderLayerParent<Sheep, SheepModel<Sheep>> context) {
        super(context);
    }

    @Inject(method = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/entity/passive/SheepEntity;FFFFFF)V", at = @At("RETURN"))
    private void bedrockify$renderWoolColorAfterShearing(PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, int light, Sheep sheepEntity, float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch, CallbackInfo ci) {
        if (!BedrockifyClient.getInstance().settings.sheepColors || SheepSkinResource.TEXTURE_SHEARED == null) {
            return;
        }

        final Model sheepModel = this.getParentModel();
        final int color;
        if (sheepEntity.hasCustomName() && "jeb_".equals(sheepEntity.getName().getString())) {
            final int baseColorId = sheepEntity.tickCount / 25 + sheepEntity.getId();
            final int colorLength = DyeColor.values().length;
            final int currentColorId = baseColorId % colorLength;
            final int nextColorId = (baseColorId + 1) % colorLength;
            float gradientDelta = ((float)(sheepEntity.tickCount % 25) + tickDelta) / 25.0f;
            int currentColor = Sheep.getColor(DyeColor.byId(currentColorId));
            int nextColor = Sheep.getColor(DyeColor.byId(nextColorId));
            color = FastColor.ARGB32.lerp(gradientDelta, currentColor, nextColor);
        } else {
            color = Sheep.getColor(sheepEntity.getColor());
        }
        VertexConsumer vertexConsumer = vertexConsumerProvider.getBuffer(sheepModel.renderType(SheepSkinResource.TEXTURE_SHEARED));
        sheepModel.renderToBuffer(matrixStack, vertexConsumer, light, LivingEntityRenderer.getOverlayCoords(sheepEntity, 0.075f), color);
    }
}
