package net.rafa.rustcraft.mixin.client;

import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Lets {@link net.rafa.rustcraft.client.GammaTooltip} give a vanilla option a tooltip. */
@Mixin(SimpleOption.class)
public interface SimpleOptionAccessor<T> {

    @Accessor("tooltipFactory")
    SimpleOption.TooltipFactory<T> rustcraft$getTooltipFactory();

    @Mutable
    @Accessor("tooltipFactory")
    void rustcraft$setTooltipFactory(SimpleOption.TooltipFactory<T> factory);
}
