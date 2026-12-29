package net.rafa.rustcraft.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.render.LightmapTextureManager;
import net.rafa.rustcraft.client.ClientServerConfig;
import net.rafa.rustcraft.util.GammaLimit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

/**
 * Applies the server's gamma limit where the lightmap reads the setting. The option itself is left alone: changing
 * it would be saved to {@code options.txt} and follow the player to other worlds.
 * <p>
 * The slice starts at {@code getGamma()}, so the darkness effect scale read earlier in the method is not touched.
 */
@Mixin(LightmapTextureManager.class)
public abstract class LightmapTextureManagerMixin {

    @ModifyExpressionValue(method = "update",
            slice = @Slice(from = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/option/GameOptions;getGamma()Lnet/minecraft/client/option/SimpleOption;")),
            at = @At(value = "INVOKE", target = "Ljava/lang/Double;floatValue()F", ordinal = 0))
    private float rustcraft$limitGamma(float ownGamma) {
        return GammaLimit.apply(ClientServerConfig.forceLowGamma(), ClientServerConfig.maxGamma(), ownGamma);
    }
}
