package me.juancarloscp52.bedrockify.mixin.client.features.eatingAnimations;

import me.juancarloscp52.bedrockify.client.BedrockifyClient;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public class PlayerEntityModelMixin <T extends LivingEntity> extends HumanoidModel<T> {

    @Shadow @Final public ModelPart rightSleeve;

    @Shadow @Final public ModelPart leftSleeve;

    public PlayerEntityModelMixin(ModelPart root) {
        super(root);
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at=@At("TAIL"))
    private void applyEatingAnimation(T livingEntity, float f, float g, float h, float i, float j, CallbackInfo info){
        if(!BedrockifyClient.getInstance().settings.isEatingAnimationsEnabled())
            return;
        final HumanoidArm mainArm = livingEntity.getMainArm();
        if (isEatingWithHand(livingEntity, InteractionHand.MAIN_HAND, livingEntity.getMainHandItem())) {
            playEatingAnimation(livingEntity, InteractionHand.MAIN_HAND, h, mainArm);
        } else if (isEatingWithHand(livingEntity, InteractionHand.OFF_HAND, livingEntity.getOffhandItem())) {
            playEatingAnimation(livingEntity, InteractionHand.OFF_HAND, h, mainArm.getOpposite());
        }
    }

    @Unique
    private static final float ITEM_START_TIME = 8f/20f; //in second
    @Unique
    private static final float ITEM_INTERVAL_TIME = 4f/20f; //in second

    @Unique
    private void playEatingAnimation(LivingEntity livingEntity, InteractionHand hand, float ticks, HumanoidArm targetArm) {
        float smoothingTicks = false ? (float) (ticks - Math.floor(ticks)) : 0; //if you want to add an option for spothing the anim, it's already here, just replace the false
//        float itemStartProgress = Math.min(livingEntity.getItemUseTime() + smoothingTicks, 20f* ITEM_START_TIME)/20f/ ITEM_START_TIME;
        float itemStartProgress = Math.min(livingEntity.getTicksUsingItem() + smoothingTicks, 20f * ITEM_START_TIME) * 0.05f / ITEM_START_TIME;
        float itemIntervalProgress = (livingEntity.getTicksUsingItem()/20f < ITEM_START_TIME) ? 0.0f : (((livingEntity.getTicksUsingItem() - (int) ITEM_START_TIME *20) % (int) (ITEM_INTERVAL_TIME *20)) + smoothingTicks)* ITEM_INTERVAL_TIME;
        float animPitch = itemStartProgress * -degToMatAngle(60.0f) + itemIntervalProgress * degToMatAngle(11.25f);
        float animYaw = itemStartProgress * -degToMatAngle(22.5f) + itemIntervalProgress * degToMatAngle(11.25f);
        float animRoll = itemStartProgress * -degToMatAngle(5.625f) + itemIntervalProgress * degToMatAngle(11.25f);

        if (targetArm == HumanoidArm.RIGHT) {
            this.rightArm.xRot += animPitch;
            this.rightArm.yRot += animYaw;
            this.rightArm.zRot += animRoll;
            this.rightSleeve.copyFrom(rightArm);
        } else {
            this.leftArm.xRot += animPitch;
            this.leftArm.yRot -= animYaw;
            this.leftArm.zRot += animRoll;
            this.leftSleeve.copyFrom(leftArm);
        }
    }

    @Unique
    private float degToMatAngle(float angle)
    {
//        return 7.07f * angle / 360;
        return 7.07f * angle * 0.002777778f;
    }

    @Unique
    private boolean isEatingWithHand(LivingEntity livingEntity, InteractionHand hand, ItemStack itemStack){
        return livingEntity.getUseItemRemainingTicks() >0 && livingEntity.getUsedItemHand()== hand && (itemStack.getUseAnimation() == UseAnim.EAT || itemStack.getUseAnimation() == UseAnim.DRINK);
    }
}
