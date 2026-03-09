package me.juancarloscp52.bedrockify.client.features.sheepColors;

import me.juancarloscp52.bedrockify.Bedrockify;
import me.juancarloscp52.bedrockify.client.BedrockifyClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.Mth;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.util.profiling.ProfilerFiller;

import java.io.InputStream;

public class SheepSkinResource extends SimplePreparableReloadListener<Void> {
    public static ResourceLocation TEXTURE_SHEARED = null;

    private static final ResourceLocation TEXTURE_SHEEP_SKIN = ResourceLocation.parse("textures/entity/sheep/sheep.png");
    /**
     * Specify the step to check texture resolution.<br>
     * The texture resolution is considered to be this multiple using {@link Math#ceil}.
     */
    private static final int RESOLUTION_CHECK_STEP = 16;

    @Override
    protected Void prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
        return null;
    }

    @Override
    protected void apply(Void object, ResourceManager resourceManager, ProfilerFiller profiler) {
        resourceManager.getResource(TEXTURE_SHEEP_SKIN).ifPresentOrElse(resource -> {
            try (InputStream stream = resource.open()) {
                final NativeImage nativeImage = NativeImage.read(stream);
                final int[] resClamped = clampResolution(nativeImage);

                // Vanilla texture: width = 64, height = 32
                final float imageWidthMul = (float) (resClamped[0] / 64.);
                final float imageHeightMul = (float) (resClamped[1] / 32.);
                if (!Mth.equal(imageHeightMul, imageWidthMul)) {
                    BedrockifyClient.LOGGER.warn("[{}] Illegal resolution detected on {}! BedrockIfy Sheep Colors may not work properly.", Bedrockify.class.getSimpleName(), TEXTURE_SHEEP_SKIN.getPath());
                }

                // Extract the White pixels without face.
                for (int x = 0; x < nativeImage.getWidth(); x++) {
                    for (int y = 0; y < nativeImage.getHeight(); y++) {
                        final int abgr = nativeImage.getPixelRGBA(x, y);
                        final double b = (abgr >> 16 & 0xFF) / 255.;
                        final double g = (abgr >> 8 & 0xFF) / 255.;
                        final double r = (abgr & 0xFF) / 255.;
                        final double[] hsv = rgb2hsv(r, g, b);
                        if (!isInFaceRegion(x / imageWidthMul, y / imageHeightMul) && isPixelMostlyWhite(hsv)) {
                            nativeImage.setPixelRGBA(x, y, abgr);
                        } else {
                            nativeImage.setPixelRGBA(x, y, 0);
                        }
                    }
                }

                // Register the extracted texture.
                final DynamicTexture texture = new DynamicTexture(nativeImage);
                TEXTURE_SHEARED = Minecraft.getInstance().getTextureManager().register("sheep_sheared", texture);
            } catch (Throwable ex) {
                BedrockifyClient.LOGGER.error("[%s] Unable to extract sheep texture.".formatted(Bedrockify.class.getSimpleName()), ex);
            }
        }, () -> {
            BedrockifyClient.LOGGER.error("[{}] Failed to load sheep texture: {}", Bedrockify.class.getSimpleName(), TEXTURE_SHEEP_SKIN.getPath());
        });
    }

    /**
     * Converts from RGB color space to HSV.<br>
     * All components must be clamped between <code>0.0 - 1.0</code>.
     *
     * @param r Red component.
     * @param g Green component.
     * @param b Blue component.
     * @return HSV color space: double[] { h: [0, 360), s: [0, 1], v: [0, 1] }
     * @see <a href="https://stackoverflow.com/questions/8022885/rgb-to-hsv-color-in-javascript/54070620#54070620">https://stackoverflow.com/questions/8022885/rgb-to-hsv-color-in-javascript/54070620#54070620</a>
     */
    public static double[] rgb2hsv(double r, double g, double b) {
        double v = Math.max(Math.max(r, g), b), c = v - Math.min(Math.min(r, g), b);
        var h = c != 0.0 ? ((v == r) ? (g - b) / c : ((v == g) ? 2 + (b - r) / c : 4 + (r - g) / c)) : 0.0;
        return new double[]{60 * (h < 0 ? h + 6 : h), v != 0.0 ? c / v : 0.0, v};
    }

    /**
     * Calculates and Clamps the resolution to make easy to determine the face region.
     *
     * @param nativeImage Target image.
     * @return Clamped resolution.
     */
    private static int[] clampResolution(NativeImage nativeImage) {
        final int[] ret = new int[2];
        ret[0] = (int) (Math.ceil(nativeImage.getWidth() / (float) RESOLUTION_CHECK_STEP)) * RESOLUTION_CHECK_STEP;
        ret[1] = (int) (Math.ceil(nativeImage.getHeight() / (float) RESOLUTION_CHECK_STEP)) * RESOLUTION_CHECK_STEP;
        return ret;
    }

    /**
     * The hardcoded method to determine the face region.<br>
     * Parameters must be normalized to match vanilla resolution.
     *
     * @param normalizedX The normalized coordinate of x.
     * @param normalizedY The normalized coordinate of y.
     * @return <code>true</code> if the position is in the face region.
     */
    private static boolean isInFaceRegion(float normalizedX, float normalizedY) {
        return normalizedX >= 8 && normalizedX < 14 && normalizedY >= 9 && normalizedY < 12;
    }

    /**
     * @param hsv Target HSV color.
     */
    private static boolean isPixelMostlyWhite(double[] hsv) {
        return hsv[1] < 0.11 && hsv[2] > 0.82;
    }
}
