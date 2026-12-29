package net.rafa.rustcraft.item.custom;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;
import net.rafa.rustcraft.item.ModItems;
import net.rafa.rustcraft.thirst.WaterType;

import java.util.List;

/** An empty bottle or jug. Right-click on a water source to fill it; salt or fresh depends on the biome. */
public class EmptyWaterContainerItem extends Item {
    private final boolean jug;

    public EmptyWaterContainerItem(Settings settings, boolean jug) {
        super(settings);
        this.jug = jug;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        BlockHitResult hit = raycast(world, user, RaycastContext.FluidHandling.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return TypedActionResult.pass(stack);
        }
        BlockPos pos = hit.getBlockPos();
        if (!world.canPlayerModifyAt(user, pos) || !world.getFluidState(pos).isIn(FluidTags.WATER)) {
            return TypedActionResult.pass(stack);
        }

        ItemStack filled = new ItemStack(ModItems.waterContainer(WaterType.at(world, pos), jug));
        world.playSound(user, user.getX(), user.getY(), user.getZ(),
                SoundEvents.ITEM_BOTTLE_FILL, SoundCategory.NEUTRAL, 1.0f, 1.0f);
        world.emitGameEvent(user, GameEvent.FLUID_PICKUP, pos);
        user.incrementStat(Stats.USED.getOrCreateStat(this));
        // creativeOverride = false: with the vanilla default, creative players only get the filled item when they
        // don't already have one, so every fill after the first would do nothing
        return TypedActionResult.success(ItemUsage.exchangeStack(stack, user, filled, false), world.isClient());
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType tooltipType) {
        tooltip.add(Text.translatable("tooltip.rustcraft.water.empty_container").formatted(Formatting.GRAY));
    }
}
