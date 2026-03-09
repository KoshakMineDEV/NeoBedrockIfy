package me.juancarloscp52.bedrockify.client.features.heldItemTooltips.tooltip;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

public class ContainerTooltip extends Tooltip {
    String translationKey;

    public ContainerTooltip(ItemStack item){
        this.translationKey = item.getDescriptionId();
        this.primaryValue = item.getCount();
    }

    @Override
    public MutableComponent getTooltipText() {
        MutableComponent tooltip = Component.translatable(translationKey);
        tooltip.append(" x").append(String.valueOf(primaryValue));
        return tooltip;
    }
}
