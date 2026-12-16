package com.zacmods.minersvacuum;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTabs;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;

public class MinersVacuum implements ModInitializer {
	public static final String MOD_ID = "minersvacuum";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModContent.register();

		// Show the box in the Functional Blocks creative tab.
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
				.register(output -> output.accept(ModContent.MINERS_VACUUM_ITEM));

		// "Crafting": sneak + right-click an allay while holding a chest.
		UseEntityCallback.EVENT.register(AllayCapture::onUseEntity);

		LOGGER.info("Miner's Vacuum loaded");
	}
}
