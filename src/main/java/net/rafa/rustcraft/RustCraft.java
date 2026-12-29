package net.rafa.rustcraft;

import net.fabricmc.api.ModInitializer;

import net.rafa.rustcraft.block.ModBlocks;
import net.rafa.rustcraft.block.entity.ModBlockEntities;
import net.rafa.rustcraft.command.RustCommands;
import net.rafa.rustcraft.config.ConfigSync;
import net.rafa.rustcraft.config.ModGameRules;
import net.rafa.rustcraft.config.RustConfig;
import net.rafa.rustcraft.data.ModAttachments;
import net.rafa.rustcraft.data.ModComponents;
import net.rafa.rustcraft.data.PlayerDataEvents;
import net.rafa.rustcraft.thirst.PlayerTickHandler;
import net.rafa.rustcraft.thirst.WorldDrinking;
import net.rafa.rustcraft.item.ModGroups;
import net.rafa.rustcraft.item.ModItems;
import net.rafa.rustcraft.networking.ModPayloads;
import net.rafa.rustcraft.screen.ModScreenHandlers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RustCraft implements ModInitializer {
	public static final String MOD_ID = "rustcraft";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
        // Config first: other systems read it while registering and ticking
        RustConfig.load();
        ModGameRules.init();

        ModComponents.register();

        // Items and blocks first: the creative tabs are filled from what they registered
        ModItems.registerModItems();
        ModBlocks.registerModBlocks();
        ModGroups.registerModItemGroups();
        ModBlockEntities.registerModBlockEntities();
        ModScreenHandlers.registerScreenHandlers();

        PlayerTickHandler.register();
        WorldDrinking.register();

        ModPayloads.register();
        ConfigSync.register();
        RustCommands.register();

        ModAttachments.init();
        PlayerDataEvents.register();
    }
}