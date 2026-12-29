package net.rafa.rustcraft.item.custom;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;
import net.rafa.rustcraft.config.RustConfig;
import net.rafa.rustcraft.data.ModComponents;
import net.rafa.rustcraft.item.ModItems;
import net.rafa.rustcraft.thirst.Hydration;
import net.rafa.rustcraft.thirst.WaterType;

import java.util.List;

/**
 * A bottle or jug filled with one kind of water. Drinking uses one sip (vanilla drinking animation); the sips left are
 * the {@code rustcraft:water_amount} component, and a missing component means full. An empty container turns into
 * the empty bottle or jug, which is refilled at a water source ({@link EmptyWaterContainerItem}).
 */
public class WaterContainerItem extends Item {
    private static final int DRINK_TICKS = 32;
    private static final int BAR_COLOR = 0x3F76E4;

    private final WaterType type;
    private final boolean jug;

    public WaterContainerItem(Settings settings, WaterType type, boolean jug) {
        super(settings);
        this.type = type;
        this.jug = jug;
    }

    /** Sips of a full container (from the config). */
    public int capacity() {
        RustConfig.Drinking config = RustConfig.get().drinking;
        return jug ? config.jugSips : config.bottleSips;
    }

    public int amount(ItemStack stack) {
        return Math.min(capacity(), stack.getOrDefault(ModComponents.WATER_AMOUNT, capacity()));
    }

    @Override
    public UseAction getUseAction(ItemStack stack) {
        return UseAction.DRINK;
    }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) {
        return DRINK_TICKS;
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        user.setCurrentHand(hand);
        return TypedActionResult.consume(stack);
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        if (!(user instanceof PlayerEntity player)) {
            return stack;
        }
        if (user instanceof ServerPlayerEntity serverPlayer) {
            Hydration.sip(serverPlayer, type);
        }
        if (player.getAbilities().creativeMode) {
            return stack;
        }
        int left = amount(stack) - 1;
        if (left <= 0) {
            return new ItemStack(jug ? ModItems.EMPTY_JUG : ModItems.EMPTY_BOTTLE);
        }
        stack.set(ModComponents.WATER_AMOUNT, left);
        return stack;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType tooltipType) {
        Formatting color = switch (type) {
            case FRESH -> Formatting.AQUA;
            case SALT -> Formatting.YELLOW;
            case PURIFIED -> Formatting.GREEN;
        };
        tooltip.add(Text.translatable(type.tooltipKey()).formatted(color));
        tooltip.add(Text.translatable("tooltip.rustcraft.water.amount", amount(stack), capacity()).formatted(Formatting.GRAY));
    }

    // The bar under the item shows how full it is, only once it is not full anymore
    @Override
    public boolean isItemBarVisible(ItemStack stack) {
        return amount(stack) < capacity();
    }

    @Override
    public int getItemBarStep(ItemStack stack) {
        return Math.round(13f * amount(stack) / capacity());
    }

    @Override
    public int getItemBarColor(ItemStack stack) {
        return BAR_COLOR;
    }
}
