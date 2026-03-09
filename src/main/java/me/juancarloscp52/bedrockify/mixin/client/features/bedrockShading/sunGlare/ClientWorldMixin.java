package me.juancarloscp52.bedrockify.mixin.client.features.bedrockShading.sunGlare;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import me.juancarloscp52.bedrockify.client.BedrockifyClient;
import me.juancarloscp52.bedrockify.client.features.bedrockShading.BedrockSunGlareShading;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientLevel.class)
public abstract class ClientWorldMixin {
    @Shadow
    private @Final Minecraft minecraft;

    /**
     * Modify the Sky color based on Camera angle.
     *
     * @return modified sky color
     */
    //@Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
    @ModifyReturnValue(method = "getSkyColor", at = @At("RETURN"))
    private Vec3 bedrockify$modifySkyColor(Vec3 original, @Local(ordinal = 0, argsOnly = true) float tickDelta) {
        final BedrockSunGlareShading sunGlareShading = BedrockifyClient.getInstance().bedrockSunGlareShading;
        if (!sunGlareShading.shouldApplyShading() || this.minecraft.level == null) {
            return original;
        }

        final float rainGradient = this.minecraft.level.getRainLevel(tickDelta);
        final float angleDiff = sunGlareShading.getSunAngleDiff();

        // Closer to the Sun, Darken the Sky, based on camera angle. Use a different multiplier for each channel in order to better match bedrock edition sky color.
        final float multiplierBlue = Mth.clampedLerp(sunGlareShading.getSkyAttenuation(), 1f, angleDiff + rainGradient);
        if (Mth.equal(multiplierBlue, 1f)) {
            return original;
        }
        final float multiplierRed = Mth.clampedLerp(sunGlareShading.getSkyAttenuation()-0.16f, 1f, angleDiff + rainGradient);
        final float multiplierGreen = Mth.clampedLerp(sunGlareShading.getSkyAttenuation()-0.06f, 1f, angleDiff + rainGradient);

        return original.multiply(multiplierRed, multiplierGreen, multiplierBlue);
    }

    @ModifyReturnValue(method = "getCloudColor", at = @At("RETURN"))
    private Vec3 bedrockify$modifyCloudsColor(Vec3 original) {
        BedrockSunGlareShading sunGlareShading = BedrockifyClient.getInstance().bedrockSunGlareShading;
        return original.scale(Mth.clampedLerp(0.8d, 1.0d, sunGlareShading.getSunRadiusDelta()));
    }

}
