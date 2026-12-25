package com.zacmods.minersvacuum;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTabs;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@Mod(MinersVacuum.MOD_ID)
public class MinersVacuum {
	public static final String MOD_ID = "minersvacuum";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	public MinersVacuum(IEventBus modBus) {
		ModContent.register(modBus);

		modBus.addListener(MinersVacuum::addToCreativeTab);
		modBus.addListener(MinersVacuum::registerCapabilities);

		// "Crafting": sneak + right-click an allay while holding a chest.
		NeoForge.EVENT_BUS.addListener(MinersVacuum::onEntityInteract);

		LOGGER.info("Miner's Vacuum loaded");
	}

	/** Shows the box in the Functional Blocks creative tab. */
	private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
			event.accept(ModContent.MINERS_VACUUM_ITEM.get());
		}
	}

	/** Lets pipes and other automation from NeoForge mods use the storage (never the filter row). */
	private static void registerCapabilities(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(Capabilities.Item.BLOCK, ModContent.MINERS_VACUUM_BLOCK_ENTITY.get(),
				(box, side) -> VanillaContainerWrapper.of(box));
	}

	private static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
		InteractionResult result = AllayCapture.onUseEntity(event.getEntity(), event.getLevel(), event.getHand(), event.getTarget());

		if (result != InteractionResult.PASS) {
			event.setCancellationResult(result);
			event.setCanceled(true);
		}
	}
}
