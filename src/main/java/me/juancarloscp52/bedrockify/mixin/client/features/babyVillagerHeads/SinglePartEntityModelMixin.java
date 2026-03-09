package me.juancarloscp52.bedrockify.mixin.client.features.babyVillagerHeads;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HierarchicalModel.class)
public abstract class SinglePartEntityModelMixin <E extends Entity> extends EntityModel<E> {

    @Inject(method = "renderToBuffer", at = @At("HEAD"), cancellable = true)
    protected void injectCustomBabyRender(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color, CallbackInfo ci){
        //Empty injection to be modified in child mixin (see https://www.fabricmc.net/wiki/tutorial:mixinheritance)
    }
}
