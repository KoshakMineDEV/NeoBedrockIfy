package me.juancarloscp52.bedrockify.mixin;

import me.juancarloscp52.bedrockify.mixin.featureManager.MixinFeatureManager;
import net.neoforged.fml.ModList;
import org.apache.logging.log4j.LogManager;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public class BedrockIfyMixinPlugin  implements IMixinConfigPlugin {
    @Override
    public void onLoad(String mixinPackage) {
        MixinFeatureManager.loadMixinSettings();
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if(mixinClassName.equals("me.juancarloscp52.bedrockify.mixin.client.features.heldItemTooltips.ItemTooltipsMixin") && ModList.get().isLoaded("held-item-info")){
            LogManager.getLogger().info("The mod \"Held Item Info\" has been detected. This mod is not totally compatible with BedrockIfy. BedrockIfy Held Item Tooltips has been disabled.");
            return false;
        }
        if(mixinClassName.contains("detailArmorBar") && !ModList.get().isLoaded("detailab")){
            return false;
        }
        if(mixinClassName.contains("appleskin") && !ModList.get().isLoaded("appleskin")){
            return false;
        }
        if (mixinClassName.contains("me.juancarloscp52.bedrockify.mixin.client.features.eatingAnimations") && ModList.get().isLoaded("notenoughanimations")) {
            LogManager.getLogger().info("The mod \"Not Enough Animations\" has been detected. This mod is not totally compatible with BedrockIfy. BedrockIfy Eating Animations is now disabled.");
            return false;
        }

        return MixinFeatureManager.isFeatureEnabled(mixinClassName);
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {

    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {

    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {

    }
}
