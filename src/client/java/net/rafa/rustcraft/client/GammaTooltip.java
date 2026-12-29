package net.rafa.rustcraft.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.text.Text;
import net.rafa.rustcraft.mixin.client.SimpleOptionAccessor;

/** Tells the player, on the brightness slider in the video settings, that the server limits it. */
public final class GammaTooltip {
    private GammaTooltip() {}

    public static void register() {
        // The options don't exist yet when mods are initialized
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> addTo(client.options.getGamma()));
    }

    @SuppressWarnings("unchecked")
    private static void addTo(SimpleOption<Double> gamma) {
        SimpleOptionAccessor<Double> option = (SimpleOptionAccessor<Double>) (Object) gamma;
        SimpleOption.TooltipFactory<Double> original = option.rustcraft$getTooltipFactory();
        option.rustcraft$setTooltipFactory(value -> ClientServerConfig.forceLowGamma()
                ? Tooltip.of(Text.translatable("options.rustcraft.gamma_limited", Math.round(ClientServerConfig.maxGamma() * 100)))
                : original.apply(value));
    }
}
